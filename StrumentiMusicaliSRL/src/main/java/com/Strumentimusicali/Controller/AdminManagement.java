// Definizione del package in cui si trova il Controller
package com.Strumentimusicali.Controller;

// Importazioni delle librerie Jakarta per la gestione delle richieste, risposte e caricamento file (Part)
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

// Importazioni dei Modelli (POJO) e dei DAO (Data Access Object)
import com.Strumentimusicali.model.mo.*;
import com.Strumentimusicali.model.dao.*;

// Importazioni dei servizi globali (Configurazione e Logging)
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

// Importazioni utility Java (Gestione file, liste e livelli di log)
import java.io.File;
import java.util.List;
import java.util.logging.Level;

/**
 * Controller dedicato all'Area Amministratore.
 * Gestisce il catalogo (incluso l'upload di immagini), gli utenti e gli ordini.
 */
public class AdminManagement {

    /* * ====================================================================
     * METODO DI SICUREZZA (ROLE-BASED ACCESS CONTROL - RBAC)
     * Questo metodo privato verifica che l'utente esista in sessione
     * e che abbia effettivamente il ruolo di "admin".
     * ==================================================================== */
    private static boolean isAdmin(HttpServletRequest request) {
        // Recupera l'oggetto Utente salvato nella RAM del server (Sessione)
        Utente utente = (Utente) request.getSession().getAttribute("utenteLoggato");
        // Ritorna true SOLO SE l'utente non è nullo E il suo ruolo è esattamente "admin"
        return utente != null && "admin".equals(utente.getRuolo());
    }

    /* * ====================================================================
     * 1. DASHBOARD UTENTI (Visualizzazione Lista)
     * ==================================================================== */
    public static void dashboard(HttpServletRequest request, HttpServletResponse response) {
        // Controllo di Sicurezza: Se non sei admin, vieni cacciato e rimandato al login.
        // Previene attacchi di tipo "Forced Browsing" (accesso diretto tramite URL).
        if (!isAdmin(request)) {
            request.setAttribute("viewUrl", "login");
            return;
        }

        DAOFactory daoFactory = null;
        try {
            // Ottiene la Factory appropriata (MySQLJDBCDAOFactory)
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            // Inizia la transazione disabilitando l'autocommit
            daoFactory.beginTransaction();

            // Usa il DAO per estrarre tutti gli utenti dal database
            List<Utente> listaUtenti = daoFactory.getUtenteDAO().findAll();
            // Salva la lista nella request affinché la JSP possa leggerla ed iterarla
            request.setAttribute("listaUtenti", listaUtenti);

            // Passa la palla al Dispatcher indicando quale View caricare
            request.setAttribute("viewUrl", "admin_dashboard");

            // Conferma la transazione (in questo caso è solo una lettura, ma è buona norma chiuderla)
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore Dashboard Admin", e);
        } finally {
            // Rilascia le risorse e chiude la connessione al DB
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 2. AZIONI SUGLI UTENTI (Blocca, Sblocca, Promuovi, Rimuovi)
     * ==================================================================== */
    public static void gestioneUtente(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            // Estrae i parametri inviati dal modulo HTML
            int utenteId = Integer.parseInt(request.getParameter("utenteId"));
            String action = request.getParameter("action");

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();

            // In base al valore di 'action', richiama il metodo del DAO corrispondente
            switch (action) {
                case "blocca": utenteDAO.cambiaStatoBlocco(utenteId, true); break;
                case "sblocca": utenteDAO.cambiaStatoBlocco(utenteId, false); break;
                case "promuovi": utenteDAO.cambiaRuolo(utenteId, "admin"); break;
                case "demuovi": utenteDAO.cambiaRuolo(utenteId, "cliente"); break;
            }

            daoFactory.commitTransaction();

            /* * PATTERN PRG (Post-Redirect-Get)
             * Invece di fare un "forward" alla JSP, forziamo il browser a fare un Redirect (GET)
             * verso la dashboard. Questo impedisce all'utente di ripetere l'azione per sbaglio
             * premendo F5 (aggiorna pagina).
             */
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=AdminManagement.dashboard");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 3. CATALOGO ADMIN (Visualizzazione lista prodotti e scorte)
     * ==================================================================== */
    public static void catalogo(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            // Estrae i prodotti e li invia alla vista
            request.setAttribute("listaProdotti", daoFactory.getStrumentoDAO().findAll());
            request.setAttribute("viewUrl", "admin_catalogo");
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 4. MOSTRA IL FORM DI AGGIUNTA/MODIFICA PRODOTTO
     * ==================================================================== */
    public static void viewGestioneProdotto(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            String idParam = request.getParameter("id");

            // Se nella request è presente un ID, significa che stiamo MODIFICANDO un prodotto
            if (idParam != null && !idParam.isEmpty()) {
                daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
                daoFactory.beginTransaction();
                // Recuperiamo il prodotto dal DB per pre-compilare i campi del form HTML
                request.setAttribute("prodotto", daoFactory.getStrumentoDAO().findById(Integer.parseInt(idParam)));
                daoFactory.commitTransaction();
            }
            // Se l'ID non c'è, la JSP caricherà un form vuoto per la CREAZIONE
            request.setAttribute("viewUrl", "admin_gestione_prodotto");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 5. SALVATAGGIO PRODOTTO (Gestisce l'upload fisico delle immagini)
     * ==================================================================== */
    public static void gestioneProdotto(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            // Estrazione di tutti i parametri testuali del modulo
            String idParam = request.getParameter("id");
            String nome = request.getParameter("nome");
            String marca = request.getParameter("marca");
            String categoria = request.getParameter("categoria");
            String descrizione = request.getParameter("descrizione");
            // Gestione dei decimali: sostituisce eventuale virgola con il punto per il cast a Double
            double prezzo = Double.parseDouble(request.getParameter("prezzo").replace(",", "."));
            int quantita = Integer.parseInt(request.getParameter("quantitaDisponibile"));

            // Le checkbox in HTML restituiscono 'null' se non spuntate
            boolean inVetrina = request.getParameter("inVetrina") != null;
            boolean attivo = request.getParameter("attivo") != null;

            /* * --- GESTIONE UPLOAD IMMAGINE (Multipart/form-data) --- */
            String urlImmagine = request.getParameter("urlImmagineEsistente");
            // getPart estrae il file fisico dalla richiesta HTTP
            Part filePart = request.getPart("immagine");

            // Se l'admin ha caricato un file valido (dimensione > 0)
            if (filePart != null && filePart.getSize() > 0) {
                // Trova la cartella reale in cui Tomcat sta eseguendo il progetto, e aggiunge "/images"
                String uploadPath = request.getServletContext().getRealPath("") + File.separator + "images";
                File uploadDir = new File(uploadPath);
                // Crea la cartella se non esiste
                if (!uploadDir.exists()) uploadDir.mkdir();

                /* * Sanitizzazione del nome del file:
                 * Rimuove eventuali caratteri speciali per evitare errori sui diversi sistemi operativi
                 * o vulnerabilità (es: path traversal). */
                String fileName = filePart.getSubmittedFileName().replaceAll("[^a-zA-Z0-9\\.\\-]", "_");

                // Scrive fisicamente il file sul disco del server
                filePart.write(uploadPath + File.separator + fileName);

                // Salva il percorso relativo da mettere nel database (es. "images/chitarra.jpg")
                urlImmagine = "images/" + fileName;
            }

            /* * --- DISTINZIONE TRA CREATE E UPDATE --- */
            if (idParam == null || idParam.isEmpty()) {
                // Nessun ID: stiamo creando un NUOVO prodotto
                strumentoDAO.create(nome, marca, categoria, descrizione, prezzo, quantita, urlImmagine, inVetrina);
            } else {
                // ID presente: stiamo MODIFICANDO un prodotto esistente
                Strumento s = new Strumento();
                s.setId(Integer.parseInt(idParam));
                s.setNome(nome); s.setMarca(marca); s.setCategoria(categoria);
                s.setDescrizione(descrizione); s.setPrezzo(prezzo);
                s.setQuantitaDisponibile(quantita); s.setUrlImmagine(urlImmagine);
                s.setInVetrina(inVetrina); s.setAttivo(attivo);

                strumentoDAO.update(s);
            }

            daoFactory.commitTransaction();
            // Redirect al catalogo per vedere il prodotto appena salvato (Pattern PRG)
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=AdminManagement.catalogo");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore salvataggio prodotto", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 6. GESTIONE ORDINI (Visualizzazione della lista ordini globale)
     * ==================================================================== */
    public static void ordini(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            // A differenza dello storico lato cliente (che cerca per ID Utente), qui cerchiamo TUTTI gli ordini
            request.setAttribute("listaOrdini", daoFactory.getOrdineDAO().trovaTutti());
            request.setAttribute("viewUrl", "admin_ordini");
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 7. AGGIORNA STATO ORDINE (Es. da "In elaborazione" a "Spedito")
     * ==================================================================== */
    public static void gestioneOrdine(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            long idOrdine = Long.parseLong(request.getParameter("idOrdine"));
            String nuovoStato = request.getParameter("nuovoStato");

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();

            // Prima si recupera l'ordine esistente...
            Ordine ordine = ordineDAO.trovaPerId(idOrdine);
            if (ordine != null) {
                // ...poi si modifica lo stato e si esegue l'update
                ordine.setStato(nuovoStato);
                ordineDAO.aggiorna(ordine);
            }

            daoFactory.commitTransaction();
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=AdminManagement.ordini");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}