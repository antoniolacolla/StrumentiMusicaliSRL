package com.Strumentimusicali.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import com.Strumentimusicali.model.mo.Carrello;
import com.Strumentimusicali.model.mo.Strumento;
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.StrumentoDAO;
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class CartManagement {

    // 1. Recupera il carrello (cerca prima in Sessione, se vuoto lo ricarica dal TUO Cookie!)
    private static Carrello getCarrello(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession();
        Carrello carrello = (Carrello) session.getAttribute("carrello");

        if (carrello == null) {
            carrello = new Carrello();

            // Tenta di recuperare i dati usando la tua factory dei cookie!
            try {
                Map<String, Object> cookieParams = new HashMap<>();
                cookieParams.put("request", request);
                cookieParams.put("response", response);
                DAOFactory cookieFactory = DAOFactory.getDAOFactory(Configuration.COOKIE_IMPL, cookieParams);
                cookieFactory.beginTransaction();

                // Legge i dati grezzi dal cookie (es. "1:2#3:1")
                Map<Integer, Integer> prodottiDalCookie = cookieFactory.getCarrelloDAO().getProdottiCarrello();

                // Se ci sono prodotti nel cookie, interroghiamo il DB per ricostruire gli oggetti Strumento
                if (prodottiDalCookie != null && !prodottiDalCookie.isEmpty()) {
                    DAOFactory dbFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
                    dbFactory.beginTransaction();
                    StrumentoDAO strumentoDAO = dbFactory.getStrumentoDAO();

                    for (Map.Entry<Integer, Integer> entry : prodottiDalCookie.entrySet()) {
                        Strumento strumento = strumentoDAO.findById(entry.getKey());
                        if (strumento != null) {
                            carrello.aggiungiProdotto(strumento, entry.getValue());
                        }
                    }
                    dbFactory.commitTransaction();
                }
            } catch (Exception e) {
                LogService.getApplicationLogger().log(Level.WARNING, "Impossibile leggere il carrello dai cookie", e);
            }

            session.setAttribute("carrello", carrello);
        }
        return carrello;
    }

    // 2. Metodo per SCRIVERE fisicamente il Cookie nel browser
    private static void salvaCarrelloNeiCookie(Carrello carrello, HttpServletResponse response) {
        StringBuilder cartValue = new StringBuilder();
        for (Map.Entry<Strumento, Integer> entry : carrello.getProdottiConQuantita().entrySet()) {
            if (cartValue.length() > 0) {
                cartValue.append("#");
            }
            cartValue.append(entry.getKey().getId()).append(":").append(entry.getValue());
        }

        Cookie cartCookie = new Cookie("carrello", cartValue.toString());
        if (carrello.getProdottiConQuantita().isEmpty()) {
            cartCookie.setMaxAge(0); // Elimina il cookie se il carrello è svuotato
        } else {
            cartCookie.setMaxAge(60 * 60 * 24 * 7); // Salva il cookie per 7 giorni!
        }
        cartCookie.setPath("/");
        response.addCookie(cartCookie);
    }

    // Visualizza la pagina del carrello
    public static void view(HttpServletRequest request, HttpServletResponse response) {
        getCarrello(request, response); // Assicura che esista e lo carica dai cookie se serve
        request.setAttribute("viewUrl", "carrello");
    }

    // Aggiunge un prodotto al carrello
    public static void add(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            int prodottoId = Integer.parseInt(request.getParameter("prodottoId"));
            int quantita = Integer.parseInt(request.getParameter("quantita"));

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            Strumento strumento = strumentoDAO.findById(prodottoId);
            if (strumento != null) {
                Carrello carrello = getCarrello(request, response);
                carrello.aggiungiProdotto(strumento, quantita);

                // MAGIA: Scriviamo l'aggiornamento nel browser
                salvaCarrelloNeiCookie(carrello, response);
            }
            daoFactory.commitTransaction();

            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=CartManagement.view");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore aggiunta carrello", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Aggiorna la quantità di un prodotto
    public static void update(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            int prodottoId = Integer.parseInt(request.getParameter("prodottoId"));
            int quantita = Integer.parseInt(request.getParameter("quantita"));

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            Strumento strumento = strumentoDAO.findById(prodottoId);
            if (strumento != null) {
                Carrello carrello = getCarrello(request, response);
                carrello.aggiornaQuantita(strumento, quantita);

                // MAGIA: Scriviamo l'aggiornamento nel browser
                salvaCarrelloNeiCookie(carrello, response);
            }
            daoFactory.commitTransaction();

            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=CartManagement.view");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore aggiornamento carrello", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Rimuove un prodotto dal carrello
    public static void remove(HttpServletRequest request, HttpServletResponse response) {
        try {
            int prodottoId = Integer.parseInt(request.getParameter("prodottoId"));
            Carrello carrello = getCarrello(request, response);
            carrello.rimuoviProdotto(prodottoId);

            // MAGIA: Scriviamo l'aggiornamento nel browser
            salvaCarrelloNeiCookie(carrello, response);

            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=CartManagement.view");
        } catch (Exception e) {
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore rimozione carrello", e);
        }
    }
}