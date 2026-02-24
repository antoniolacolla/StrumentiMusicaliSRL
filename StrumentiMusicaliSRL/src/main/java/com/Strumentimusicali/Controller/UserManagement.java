package com.Strumentimusicali.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import com.Strumentimusicali.model.mo.Utente;
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.UtenteDAO;
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.logging.Level;

public class UserManagement {

    // Mostra la pagina di login
    public static void viewLogin(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("viewUrl", "login");
    }

    // Mostra la pagina di registrazione
    public static void viewRegistrazione(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("viewUrl", "registrazione");
    }

    // Effettua il Login (CON PASSWORD IN CHIARO E CREAZIONE COOKIE)
    public static void login(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();

            // Cerca l'utente per email
            Utente utente = utenteDAO.findByEmail(email);

            // Confronta la password digitata direttamente con quella nel DB (in chiaro)
            if (utente != null && utente.getPassword().equals(password)) {
                if (utente.isBloccato()) {
                    request.setAttribute("errore", "Account bloccato. Contatta l'amministratore.");
                    request.setAttribute("viewUrl", "login");
                } else {
                    HttpSession session = request.getSession();
                    session.setAttribute("utenteLoggato", utente);

                    // --- MAGIA COOKIE UTENTE ---
                    Cookie userCookie = new Cookie("emailUtente", utente.getEmail());
                    userCookie.setMaxAge(60 * 60 * 24 * 7); // Scade tra 7 giorni
                    userCookie.setPath("/");
                    response.addCookie(userCookie);
                    // ---------------------------

                    response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=HomeManagement.view");
                }
            } else {
                request.setAttribute("errore", "Email o password errati!");
                request.setAttribute("viewUrl", "login");
            }
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel login", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Effettua la Registrazione (CON PASSWORD IN CHIARO E CREAZIONE COOKIE)
    public static void registra(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            String nome = request.getParameter("nome");
            String cognome = request.getParameter("cognome");
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();

            // Controlla se l'email esiste già
            if (utenteDAO.findByEmail(email) != null) {
                request.setAttribute("errore", "Email già in uso!");
                request.setAttribute("viewUrl", "registrazione");
            } else {
                // Salva il nuovo utente con la password in chiaro
                Utente nuovoUtente = utenteDAO.create(nome, cognome, email, password, "cliente");

                HttpSession session = request.getSession();
                session.setAttribute("utenteLoggato", nuovoUtente);

                // --- MAGIA COOKIE UTENTE ---
                Cookie userCookie = new Cookie("emailUtente", nuovoUtente.getEmail());
                userCookie.setMaxAge(60 * 60 * 24 * 7); // Scade tra 7 giorni
                userCookie.setPath("/");
                response.addCookie(userCookie);
                // ---------------------------

                response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=HomeManagement.view");
            }
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore in registrazione", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Effettua il Logout
    public static void logout(HttpServletRequest request, HttpServletResponse response) {
        try {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            // --- ELIMINAZIONE COOKIE UTENTE ---
            Cookie userCookie = new Cookie("emailUtente", "");
            userCookie.setMaxAge(0);
            userCookie.setPath("/");
            response.addCookie(userCookie);
            // ----------------------------------

            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=HomeManagement.view");
        } catch (Exception e) {
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel logout", e);
        }
    }
}