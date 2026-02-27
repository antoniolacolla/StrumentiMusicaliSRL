// Definizione del package: livello Controller dell'architettura MVC
package com.Strumentimusicali.Controller;

// Importazioni per la gestione dello stato HTTP (Request, Response, Session, Cookie)
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Importazioni dei pattern architetturali (DAO e Abstract Factory)
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.OrdineDAO;

// Importazioni dei Model Object (entità del dominio)
import com.Strumentimusicali.model.mo.Carrello;
import com.Strumentimusicali.model.mo.Ordine;
import com.Strumentimusicali.model.mo.Utente;

// Importazioni dei servizi di infrastruttura
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.List;
import java.util.logging.Level;

/**
 * Controller dedicato alla gestione del ciclo di vita degli Ordini.
 * Gestisce il flusso di Checkout (Wizard), la transazione di acquisto,
 * lo storico e la visualizzazione in sicurezza delle ricevute.
 */
public class OrderManagement {

    /* * ====================================================================
     * 1. GESTIONE DEL CHECKOUT (Implementazione del Pattern "Wizard")
     * Il checkout è diviso in 3 step. L'HTTP è stateless, quindi usiamo
     * la HttpSession come "memoria temporanea" per accumulare i dati
     * passo dopo passo prima di salvare tutto nel database.
     * ==================================================================== */
    public static void viewCheckout(HttpServletRequest request, HttpServletResponse response) {
        // Recupera il contesto transitorio dell'utente (Sessione)
        HttpSession session = request.getSession();
        Utente utenteLoggato = (Utente) session.getAttribute("utenteLoggato");
        Carrello carrello = (Carrello) session.getAttribute("carrello");

        // PRECONDIZIONE: Impedisce l'accesso se l'utente non è loggato o se il carrello è vuoto
        if (utenteLoggato == null || carrello == null || carrello.getProdottiConQuantita().isEmpty()) {
            request.setAttribute("viewUrl", "carrello");
            return;
        }

        // Identifica in quale step del Wizard ci troviamo
        String step = request.getParameter("step");

        /* * LOGICA DI MACCHINA A STATI (State Machine)
         * In base allo step corrente, cattura i parametri in ingresso dal form HTML
         * e li salva nell'oggetto Session per renderli persistenti tra un refresh e l'altro,
         * per poi istruire la View su quale blocco HTML mostrare successivamente.
         */
        if ("address".equals(step)) {
            session.setAttribute("destinatario", request.getParameter("destinatario"));
            session.setAttribute("indirizzo", request.getParameter("indirizzo"));
            session.setAttribute("citta", request.getParameter("citta"));
            session.setAttribute("cap", request.getParameter("cap"));
            // Avanza allo step successivo
            request.setAttribute("step", "payment");

        } else if ("payment".equals(step)) {
            session.setAttribute("metodoPagamento", request.getParameter("metodoPagamento"));
            // Avanza allo step di riepilogo finale
            request.setAttribute("step", "confirm");

        } else {
            // Caso di default (Fallthrough): mostra il primo step (Indirizzo)
            request.setAttribute("step", "address");
        }

        request.setAttribute("viewUrl", "checkout");
    }

    /* * ====================================================================
     * 2. CONFERMA E SALVATAGGIO (La Transazione ACID)
     * Raccoglie i dati accumulati in sessione, applica le business rules
     * e orchestra il salvataggio atomico sul database.
     * ==================================================================== */
    public static void confermaOrdine(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        Utente utenteLoggato = (Utente) session.getAttribute("utenteLoggato");
        Carrello carrello = (Carrello) session.getAttribute("carrello");

        // Secondo controllo di sicurezza (previene submission dirette e malevole via POST)
        if (utenteLoggato == null || carrello == null || carrello.getProdottiConQuantita().isEmpty()) {
            request.setAttribute("viewUrl", "carrello");
            return;
        }

        DAOFactory daoFactory = null;
        try {
            /* * TRANSAZIONE ACID (Atomicity, Consistency, Isolation, Durability)
             * beginTransaction() disabilita l'autocommit su MySQL. Questo garantisce che
             * testata_ordine e dettaglio_ordine vengano scritti insieme o per niente.
             */
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();

            // Estrazione dello stato parziale accumulato dalla memoria RAM (Sessione) nei precedenti Step
            String destinatario = (String) session.getAttribute("destinatario");
            String indirizzo = (String) session.getAttribute("indirizzo");
            String citta = (String) session.getAttribute("citta");
            String cap = (String) session.getAttribute("cap");
            String metodoPagamento = (String) session.getAttribute("metodoPagamento");

            /* * APPLICAZIONE REGOLE DI BUSINESS (Business Logic Encapsulation)
             * Il controller calcola il totale. Se il metodo è 'Contrassegno',
             * applica una maggiorazione di 2.00 euro.
             * Questa logica DEVE stare rigorosamente nel Controller, mai nella JSP.
             */
            double totale = carrello.getTotale();
            if ("Contrassegno".equals(metodoPagamento)) {
                totale += 2.00;
            }

            // Composizione stringa indirizzo
            String indirizzoCompleto = indirizzo;
            if (destinatario != null && !destinatario.trim().isEmpty()) {
                indirizzoCompleto = destinatario + " - " + indirizzo;
            }

            /* * POPOLAMENTO DEL DATA TRANSFER OBJECT (DTO)
             * Trasferisce i dati disaggregati all'interno di un'entità coesa (Ordine).
             */
            Ordine ordine = new Ordine();
            ordine.setIdUtente(utenteLoggato.getId());
            ordine.setTotale(totale);
            ordine.setStato("In elaborazione");
            ordine.setMetodoPagamento(metodoPagamento);
            ordine.setIndirizzo(indirizzoCompleto);
            ordine.setCitta(citta);
            ordine.setCap(cap);
            ordine.setProdottiAcquistati(carrello.getProdottiConQuantita());

            // DELEGA DELLA PERSISTENZA: Il DAO scriverà su DB effettuando i vari JOIN/INSERT necessari
            ordineDAO.salva(ordine);

            // COMMIT: Rende persistenti e irreversibili le scritture su MySQL
            daoFactory.commitTransaction();

            /* * ====================================================================
             * PULIZIA DELLO STATO (Server-Side RAM e Client-Side Cookie)
             * L'ordine è concluso. Dobbiamo resettare il sistema per acquisti futuri.
             * ==================================================================== */
            // 1. Pulizia Memoria RAM (Sessione)
            session.setAttribute("carrello", new Carrello());
            session.removeAttribute("destinatario");
            session.removeAttribute("indirizzo");
            session.removeAttribute("citta");
            session.removeAttribute("cap");
            session.removeAttribute("metodoPagamento");

            // 2. Pulizia Memoria Browser (Cookie Killer) -> BUG FIXATO QUI
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    // Controlla che il nome sia esattamente quello usato nel DAO dei cookie
                    if ("carrello".equals(cookie.getName())) {
                        cookie.setMaxAge(0); // Istruisce il browser a distruggere il cookie
                        cookie.setPath("/"); // Assicura che venga colpito il cookie globale dell'app
                        response.addCookie(cookie);
                        break;
                    }
                }
            }

            // Passa l'oggetto Ordine appena creato alla View per mostrare il messaggio di Successo
            request.setAttribute("ordineConfermato", ordine);
            request.setAttribute("viewUrl", "acquisto_confermato");

        } catch (Exception e) {
            /* * GESTIONE DEGLI ERRORI TRANSAZIONALI
             * Se salta la corrente al server o il database cade a metà scrittura,
             * il rollbackTransaction() disfa le modifiche parziali salvando l'integrità del DB.
             */
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore durante la conferma dell'ordine", e);
            request.setAttribute("errorMessage", "Errore nell'elaborazione dell'ordine. Riprova.");
            request.setAttribute("viewUrl", "checkout");

        } finally {
            // Rilascio rigoroso del Connection Pool JDBC
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 3. STORICO ORDINI PERSONALE (Data Retrieval filtrato)
     * ==================================================================== */
    public static void storicoOrdini(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        Utente utenteLoggato = (Utente) session.getAttribute("utenteLoggato");

        // Requisito di autorizzazione
        if (utenteLoggato == null) {
            request.setAttribute("viewUrl", "login");
            return;
        }

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            // Interroga il DB passando l'ID dell'utente in sessione per garantire l'isolamento dei dati
            List<Ordine> listaOrdini = daoFactory.getOrdineDAO().trovaPerIdUtente(utenteLoggato.getId());
            request.setAttribute("listaOrdini", listaOrdini);

            daoFactory.commitTransaction();
            request.setAttribute("viewUrl", "storico_ordini");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore caricamento storico ordini", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 4. DETTAGLIO ORDINE CON CONTROLLO DI SICUREZZA (Prevenzione IDOR)
     * ==================================================================== */
    public static void viewDettaglioOrdine(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        Utente utenteLoggato = (Utente) session.getAttribute("utenteLoggato");

        if (utenteLoggato == null) {
            request.setAttribute("viewUrl", "login");
            return;
        }

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                long idOrdine = Long.parseLong(idParam);

                // Estrae l'ordine richiesto dal DB
                Ordine ordine = daoFactory.getOrdineDAO().trovaPerId(idOrdine);

                /* * CONTROLLO DI AUTORIZZAZIONE CRITICO (IDOR Prevention)
                 * Evita che l'utente A possa vedere la fattura dell'utente B
                 * semplicemente cambiando l'ID nell'URL (es. ?id=15 in ?id=16).
                 * La vista viene generata SOLO SE chi fa la richiesta è il proprietario
                 * legittimo dell'ordine OPPURE se possiede il ruolo di "admin".
                 */
                if (ordine != null && (ordine.getIdUtente() == utenteLoggato.getId() || "admin".equals(utenteLoggato.getRuolo()))) {
                    request.setAttribute("ordine", ordine);
                }
            }

            daoFactory.commitTransaction();
            request.setAttribute("viewUrl", "dettaglio_ordine");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore caricamento dettagli ordine", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}