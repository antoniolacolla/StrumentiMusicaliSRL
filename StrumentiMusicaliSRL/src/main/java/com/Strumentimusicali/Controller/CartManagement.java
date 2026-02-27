// Definizione del package logico
package com.Strumentimusicali.Controller;

// Importazioni delle API Servlet nativamente fornite dal Web Container (es. Tomcat)
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Importazioni del Livello di Dominio (Domain Model / POJO)
import com.Strumentimusicali.model.mo.Carrello;
import com.Strumentimusicali.model.mo.Strumento;

// Importazioni del Livello di Persistenza (Data Access Object)
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.StrumentoDAO;

// Importazioni dei Servizi Infrastrutturali
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * Controller di Business per la gestione logistica del Carrello.
 * Agisce come orchestratore per mantenere sincronizzato lo stato in RAM (Sessione)
 * con lo stato persistito sul client (Cookie HTTP).
 */
public class CartManagement {

    /* * ====================================================================
     * METODO HELPER: RECUPERO E RE-IDRATAZIONE (Lazy Initialization)
     * ==================================================================== */
    /**
     * Garantisce che esista sempre un oggetto Carrello valido per la transazione corrente.
     * Se la sessione è nuova, tenta di ricostruire il carrello leggendo i Cookie pregressi.
     */
    private static Carrello getCarrello(HttpServletRequest request, HttpServletResponse response) {
        // 1. Tenta il recupero veloce dalla RAM del server (L1 Cache software)
        HttpSession session = request.getSession();
        Carrello carrello = (Carrello) session.getAttribute("carrello");

        // 2. LAZY INITIALIZATION: Se il carrello non esiste in sessione (es. primo accesso o sessione scaduta)
        if (carrello == null) {
            carrello = new Carrello();

            try {
                // Prepara il Context da iniettare nella Factory dei Cookie
                Map<String, Object> cookieParams = new HashMap<>();
                cookieParams.put("request", request);
                cookieParams.put("response", response);

                /* * PATTERN ABSTRACT FACTORY (Sorgente: Cookie)
                 * Chiediamo alla Factory un'implementazione DAO specializzata per i Cookie.
                 * Il Controller ignora totalmente come la stringa del cookie venga parsata.
                 */
                DAOFactory cookieFactory = DAOFactory.getDAOFactory(Configuration.COOKIE_IMPL, cookieParams);
                cookieFactory.beginTransaction();

                // Estrae una mappa grezza (ID Strumento -> Quantità)
                Map<Integer, Integer> prodottiSalvati = cookieFactory.getCarrelloDAO().getProdottiCarrello();
                cookieFactory.commitTransaction();

                // 3. RE-IDRATAZIONE DEL MODELLO (Sorgente: MySQL)
                if (!prodottiSalvati.isEmpty()) {
                    /* * RISOLUZIONE DEL TRUST (Zero Trust Architecture)
                     * Non ci fidiamo ciecamente dei dati nel Cookie (il prezzo potrebbe essere cambiato).
                     * Apriamo una connessione al Database relazionale per fetchare i dati reali e aggiornati.
                     */
                    DAOFactory mysqlFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
                    mysqlFactory.beginTransaction();
                    StrumentoDAO strumentoDAO = mysqlFactory.getStrumentoDAO();

                    for (Map.Entry<Integer, Integer> entry : prodottiSalvati.entrySet()) {
                        Strumento s = strumentoDAO.findById(entry.getKey());

                        // CONTROLLO DI INTEGRITÀ: Aggiunge al carrello solo se il prodotto esiste ancora ed è Attivo
                        if (s != null && s.isAttivo()) {
                            carrello.aggiungiProdotto(s, entry.getValue());
                        }
                    }
                    mysqlFactory.commitTransaction();
                }
            } catch (Exception e) {
                // Graceful Degradation: Se il cookie è corrotto, si logga l'errore e si prosegue con un carrello vuoto
                LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel caricamento del carrello dai Cookie", e);
            }

            // 4. Salva il carrello re-idratato in Sessione per i successivi accessi
            session.setAttribute("carrello", carrello);
        }
        return carrello;
    }

    /* * ====================================================================
     * METODO HELPER: SERIALIZZAZIONE E SINCRONIZZAZIONE CLIENT-SIDE
     * ==================================================================== */
    private static void salvaCarrelloNeiCookie(Carrello carrello, HttpServletRequest request, HttpServletResponse response) {
        try {
            /* * GESTIONE DELLO STATO VUOTO (Cookie Expiration)
             * Se la struttura dati in RAM è vuota, dobbiamo invalidare la cache lato client.
             */
            if (carrello.getProdottiConQuantita().isEmpty()) {
                Cookie[] cookies = request.getCookies();
                if (cookies != null) {
                    for (Cookie cookie : cookies) {
                        // Identifica il token corretto
                        if (cookie.getName().equals("carrello")) {
                            // Imposta la Time-To-Live (TTL) a 0 per forzare il browser alla cancellazione
                            cookie.setMaxAge(0);
                            cookie.setPath("/"); // Scope globale
                            response.addCookie(cookie);
                            break;
                        }
                    }
                }

            } else {
                /* * SERIALIZZAZIONE DELLO STATO POPOLATO
                 * Delega la scrittura fisica alla Abstract Factory configurata per i Cookie.
                 */
                Map<String, Object> cookieParams = new HashMap<>();
                cookieParams.put("request", request);
                cookieParams.put("response", response);

                DAOFactory cookieFactory = DAOFactory.getDAOFactory(Configuration.COOKIE_IMPL, cookieParams);
                cookieFactory.beginTransaction();

                for (Map.Entry<Strumento, Integer> entry : carrello.getProdottiConQuantita().entrySet()) {
                    cookieFactory.getCarrelloDAO().aggiungiProdotto(entry.getKey().getId(), entry.getValue());
                }
                cookieFactory.commitTransaction();
            }
        } catch (Exception e) {
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore salvataggio carrello nei Cookie", e);
        }
    }

    /* * ====================================================================
     * ACTION: VIEW (Rendering dell'Interfaccia)
     * ==================================================================== */
    public static void view(HttpServletRequest request, HttpServletResponse response) {
        getCarrello(request, response);
        request.setAttribute("viewUrl", "carrello");
    }

    /* * ====================================================================
     * ACTION: ADD (State Mutation & Transaction Management)
     * ==================================================================== */
    public static void add(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            int prodottoId = Integer.parseInt(request.getParameter("prodottoId"));
            int quantita = request.getParameter("quantita") != null ? Integer.parseInt(request.getParameter("quantita")) : 1;

            // Inizio Transazione ACID per la lettura coerente del catalogo
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            Strumento strumento = daoFactory.getStrumentoDAO().findById(prodottoId);

            /* * BUSINESS RULE VALIDATION
             * La Single Source of Truth è il DB: si verifica che ci sia sufficiente stock
             * prima di alterare lo stato in memoria RAM dell'utente.
             */
            if (strumento != null && strumento.isAttivo() && strumento.getQuantitaDisponibile() >= quantita) {
                Carrello carrello = getCarrello(request, response);
                carrello.aggiungiProdotto(strumento, quantita); // Modifica RAM
                salvaCarrelloNeiCookie(carrello, request, response); // Modifica Client
            }
            daoFactory.commitTransaction();

            /* * PATTERN PRG (Post-Redirect-Get)
             * Previene il Double-Submit forzando un redirect HTTP 302 verso la View.
             */
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=CartManagement.view");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction(); // Previene Data Inconsistency
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore aggiunta carrello", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction(); // Rilascio risorse JDBC
        }
    }

    /* * ====================================================================
     * ACTION: REMOVE
     * ==================================================================== */
    public static void remove(HttpServletRequest request, HttpServletResponse response) {
        try {
            int prodottoId = Integer.parseInt(request.getParameter("prodottoId"));
            Carrello carrello = getCarrello(request, response);

            // Sincronizzazione a due vie: Memoria Server (RAM) e Memoria Client (Cookie)
            carrello.rimuoviProdotto(prodottoId);
            salvaCarrelloNeiCookie(carrello, request, response);

            // Pattern PRG
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=CartManagement.view");

        } catch (Exception e) {
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore rimozione carrello", e);
        }
    }
}