package com.Strumentimusicali.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.OrdineDAO;
import com.Strumentimusicali.model.mo.Carrello;
import com.Strumentimusicali.model.mo.Ordine;
import com.Strumentimusicali.model.mo.Utente;
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.List;
import java.util.logging.Level;

public class OrderManagement {

    // --- 1. GESTIONE DEI PASSAGGI DEL CHECKOUT ---
    public static void viewCheckout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        Utente utenteLoggato = (Utente) session.getAttribute("utenteLoggato");
        Carrello carrello = (Carrello) session.getAttribute("carrello");

        if (utenteLoggato == null || carrello == null || carrello.getProdottiConQuantita().isEmpty()) {
            request.setAttribute("viewUrl", "carrello");
            return;
        }

        String step = request.getParameter("step");

        if ("address".equals(step)) {
            session.setAttribute("destinatario", request.getParameter("destinatario"));
            session.setAttribute("indirizzo", request.getParameter("indirizzo"));
            session.setAttribute("citta", request.getParameter("citta"));
            session.setAttribute("cap", request.getParameter("cap"));
            request.setAttribute("step", "payment");
        } else if ("payment".equals(step)) {
            session.setAttribute("metodoPagamento", request.getParameter("metodoPagamento"));
            request.setAttribute("step", "confirm");
        } else {
            request.setAttribute("step", "address");
        }

        request.setAttribute("viewUrl", "checkout");
    }


    // --- 2. CONFERMA E SALVATAGGIO DELL'ORDINE ---
    public static void confermaOrdine(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        Utente utenteLoggato = (Utente) session.getAttribute("utenteLoggato");
        Carrello carrello = (Carrello) session.getAttribute("carrello");

        if (utenteLoggato == null || carrello == null || carrello.getProdottiConQuantita().isEmpty()) {
            request.setAttribute("viewUrl", "carrello");
            return;
        }

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();

            String destinatario = (String) session.getAttribute("destinatario");
            String indirizzo = (String) session.getAttribute("indirizzo");
            String citta = (String) session.getAttribute("citta");
            String cap = (String) session.getAttribute("cap");
            String metodoPagamento = (String) session.getAttribute("metodoPagamento");

            double totale = carrello.getTotale();
            if ("Contrassegno".equals(metodoPagamento)) {
                totale += 2.00;
            }

            String indirizzoCompleto = indirizzo;
            if (destinatario != null && !destinatario.trim().isEmpty()) {
                indirizzoCompleto = destinatario + " - " + indirizzo;
            }

            Ordine ordine = new Ordine();
            ordine.setIdUtente(utenteLoggato.getId());
            ordine.setTotale(totale);
            ordine.setStato("In elaborazione");
            ordine.setMetodoPagamento(metodoPagamento);
            ordine.setIndirizzo(indirizzoCompleto);
            ordine.setCitta(citta);
            ordine.setCap(cap);
            ordine.setProdottiAcquistati(carrello.getProdottiConQuantita());

            // Metodo corretto preso dal tuo DAO
            ordineDAO.salva(ordine);

            session.setAttribute("carrello", new Carrello());
            session.removeAttribute("destinatario");
            session.removeAttribute("indirizzo");
            session.removeAttribute("citta");
            session.removeAttribute("cap");
            session.removeAttribute("metodoPagamento");

            daoFactory.commitTransaction();

            request.setAttribute("ordineConfermato", ordine);
            request.setAttribute("viewUrl", "acquisto_confermato");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore durante la conferma dell'ordine", e);
            request.setAttribute("errorMessage", "Errore nell'elaborazione dell'ordine. Riprova.");
            request.setAttribute("viewUrl", "checkout");
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }


    // --- 3. VISUALIZZA STORICO ORDINI (Per il Cliente) ---
    public static void storicoOrdini(HttpServletRequest request, HttpServletResponse response) {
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
            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();

            // Metodo corretto preso dal tuo DAO
            List<Ordine> listaOrdini = ordineDAO.trovaPerIdUtente(utenteLoggato.getId());
            request.setAttribute("listaOrdini", listaOrdini);

            daoFactory.commitTransaction();
            request.setAttribute("viewUrl", "storico_ordini");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel caricamento dello storico ordini", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }


    // --- 4. VISUALIZZA DETTAGLIO SINGOLO ORDINE ---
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
            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();

            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                // Modificato in Long perché il tuo metodo trovaPerId richiede un long
                long idOrdine = Long.parseLong(idParam);

                // Metodo corretto preso dal tuo DAO
                Ordine ordine = ordineDAO.trovaPerId(idOrdine);

                if (ordine != null && (ordine.getIdUtente() == utenteLoggato.getId() || "admin".equals(utenteLoggato.getRuolo()))) {
                    request.setAttribute("ordine", ordine);
                }
            }

            daoFactory.commitTransaction();
            request.setAttribute("viewUrl", "dettaglio_ordine");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel caricamento dei dettagli dell'ordine", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}