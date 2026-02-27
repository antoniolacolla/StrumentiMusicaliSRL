// Definizione del package: Livello dei Controller (MVC)
package com.Strumentimusicali.Controller;

// Importazioni delle API Jakarta per il protocollo HTTP e il tracciamento dello stato
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;

// Importazione delle entità di Dominio (Model)
import com.Strumentimusicali.model.mo.Utente;

// Importazioni per il Livello di Persistenza (Pattern DAO e Abstract Factory)
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.UtenteDAO;

// Importazioni per la gestione dell'ambiente e dei file di tracciamento errori
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.logging.Level;

/**
 * Controller delegato alla gestione dell'identità utente.
 * Espone i metodi per l'Autenticazione (Login), la Registrazione
 * e la distruzione del contesto di sicurezza (Logout).
 */
public class UserManagement {

    /* * ====================================================================
     * METODI DI ROUTING (Data Forwarding)
     * Limitano il proprio raggio d'azione all'impostazione della Vista.
     * ==================================================================== */
    public static void viewLogin(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("viewUrl", "login");
    }

    public static void viewRegistrazione(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("viewUrl", "registrazione");
    }

    /* * ====================================================================
     * 1. PROCEDURA DI LOGIN (Autenticazione e Creazione Stato)
     * Verifica le credenziali e instanzia i token di sessione (Server e Client).
     * ==================================================================== */
    public static void login(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            // Estrazione delle credenziali in chiaro dal payload della richiesta HTTP
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            // Istanziazione del livello di accesso dati tramite Abstract Factory
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();

            // Interrogazione del database: recupero del Data Transfer Object (DTO)
            Utente utente = utenteDAO.findByEmail(email);

            /* * FASE DI AUTENTICAZIONE E AUTORIZZAZIONE
             * 1. Verifica dell'esistenza dell'utente (utente != null)
             * 2. Validazione delle credenziali (matching della password)
             */
            if (utente != null && utente.getPassword().equals(password)) {

                /* * BUSINESS RULE: Controllo dello stato del dominio
                 * Prima di concedere l'accesso, il sistema verifica se l'amministratore
                 * ha revocato i permessi a questo specifico utente.
                 */
                if (utente.isBloccato()) {
                    // Accesso negato: si inietta un messaggio di errore e si ricarica la View
                    request.setAttribute("errorMessage", "Il tuo account è stato bloccato dall'amministratore.");
                    request.setAttribute("viewUrl", "login");
                } else {
                    /* * LOGIN COMPLETATO: GESTIONE DELLO STATO (SESSION TRACKING)
                     * Fase 1: Creazione della Sessione Server-Side.
                     * L'oggetto Utente viene salvato nella RAM del Web Container (Tomcat).
                     * Questo contesto è estremamente sicuro ma volatile (muore alla chiusura del browser).
                     */
                    HttpSession session = request.getSession();
                    session.setAttribute("utenteLoggato", utente);

                    /* * Fase 2: Creazione della Sessione Client-Side (Cookie).
                     * Per implementare la funzione "Ricordami", viene emesso un token
                     * che il browser salverà fisicamente sul disco.
                     */
                    Cookie userCookie = new Cookie("emailUtente", utente.getEmail());
                    // MaxAge definisce la persistenza del cookie in secondi (60s * 60m * 24h * 7g = 1 settimana)
                    userCookie.setMaxAge(60 * 60 * 24 * 7);
                    // Path "/" indica che il cookie è valido per l'intero perimetro dell'applicazione
                    userCookie.setPath("/");
                    response.addCookie(userCookie);

                    /* * PATTERN PRG (Post-Redirect-Get)
                     * Il login è avvenuto via POST. Per prevenire reinvii del modulo,
                     * si esegue un Redirect HTTP 302 verso la root dell'applicazione.
                     */
                    response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=HomeManagement.view");
                }
            } else {
                // Fallimento dell'autenticazione: credenziali errate o utente inesistente
                request.setAttribute("errorMessage", "Email o Password errati.");
                request.setAttribute("viewUrl", "login");
            }

            // Chiusura della transazione in sola lettura
            daoFactory.commitTransaction();

        } catch (Exception e) {
            // Gestione standard delle anomalie architetturali
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore durante il Login", e);
            request.setAttribute("errorMessage", "Si è verificato un errore di sistema.");
            request.setAttribute("viewUrl", "login");
        } finally {
            // Rilascio delle risorse JDBC
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 2. PROCEDURA DI REGISTRAZIONE (Inserimento e Auto-Login)
     * ==================================================================== */
    public static void register(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            // Lettura del payload del modulo HTML
            String nome = request.getParameter("nome");
            String cognome = request.getParameter("cognome");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String ruolo = request.getParameter("ruolo"); // Iniettato come campo hidden (solitamente "cliente")

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();

            /* * VINCOLO DI UNICITA' (Unique Constraint)
             * Verifica applicativa pre-inserimento: controlla che la mail non sia già censita.
             */
            if (utenteDAO.findByEmail(email) != null) {
                request.setAttribute("errorMessage", "Email già registrata. Effettua il login.");
                request.setAttribute("viewUrl", "registrazione");
            } else {
                // Esecuzione dell'inserimento fisico (INSERT) a database tramite DAO
                Utente nuovoUtente = utenteDAO.create(nome, cognome, email, password, ruolo);

                /* * AUTO-LOGIN POST REGISTRAZIONE
                 * Per ottimizzare la User Experience, il sistema autentica immediatamente
                 * il nuovo utente, allocando Sessione e Cookie esattamente come nel metodo login().
                 */
                HttpSession session = request.getSession();
                session.setAttribute("utenteLoggato", nuovoUtente);

                Cookie userCookie = new Cookie("emailUtente", nuovoUtente.getEmail());
                userCookie.setMaxAge(60 * 60 * 24 * 7);
                userCookie.setPath("/");
                response.addCookie(userCookie);

                // Pattern PRG: Redirect alla Vetrina
                response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=HomeManagement.view");
            }
            // Consolidamento della transazione (commit della INSERT)
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore durante la registrazione", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 3. PROCEDURA DI LOGOUT (Distruzione del contesto di sicurezza)
     * ==================================================================== */
    public static void logout(HttpServletRequest request, HttpServletResponse response) {
        try {
            /* * 1. INVALIDAZIONE LATO SERVER
             * Recupera la sessione corrente (senza crearne una nuova, passandovi 'false').
             * L'invocazione di invalidate() distrugge l'oggetto Session nella RAM di Tomcat,
             * de-allocando l'attributo "utenteLoggato".
             */
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }

            /* * 2. INVALIDAZIONE LATO CLIENT
             * Il protocollo HTTP non permette di ordinare al client di "cancellare" un cookie.
             * Il workaround standard consiste nel sovrascrivere il cookie con lo stesso nome,
             * ma impostando la sua Time-to-Live (Max-Age) a zero.
             * Questo forza il browser ad eliminare immediatamente il file dal disco.
             */
            Cookie userCookie = new Cookie("emailUtente", "");
            userCookie.setMaxAge(0);
            userCookie.setPath("/");
            response.addCookie(userCookie);

            // Pattern PRG: Instradamento finale dell'utente ormai anonimo verso la Vetrina pubblica
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=HomeManagement.view");

        } catch (Exception e) {
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore durante il logout", e);
        }
    }
}