package com.Strumentimusicali.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.StrumentoDAO;
import com.Strumentimusicali.model.mo.Strumento;
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class CatalogManagement {

    // --- METODO 1: MOSTRA TUTTO IL CATALOGO (Con filtri, ordinamento e paginazione) ---
    public static void viewCatalogo(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            List<Strumento> tuttiProdotti = strumentoDAO.findAll();

            tuttiProdotti = tuttiProdotti.stream()
                    .filter(Strumento::isAttivo)
                    .collect(Collectors.toList());

            String search = request.getParameter("search");
            String sort = request.getParameter("sort");

            if (search != null && !search.trim().isEmpty()) {
                String keyword = search.toLowerCase().trim();
                tuttiProdotti = tuttiProdotti.stream()
                        .filter(p -> p.getNome().toLowerCase().contains(keyword) ||
                                p.getMarca().toLowerCase().contains(keyword))
                        .collect(Collectors.toList());

                request.setAttribute("searchQuery", search);
            }

            if (sort != null && !sort.isEmpty()) {
                switch (sort) {
                    case "prezzo_asc":
                        tuttiProdotti.sort(Comparator.comparingDouble(Strumento::getPrezzo));
                        break;
                    case "prezzo_desc":
                        tuttiProdotti.sort((p1, p2) -> Double.compare(p2.getPrezzo(), p1.getPrezzo()));
                        break;
                    case "nome_asc":
                        tuttiProdotti.sort((p1, p2) -> p1.getNome().compareToIgnoreCase(p2.getNome()));
                        break;
                    case "nome_desc":
                        tuttiProdotti.sort((p1, p2) -> p2.getNome().compareToIgnoreCase(p1.getNome()));
                        break;
                }
                request.setAttribute("currentSort", sort);
            }

            int prodottiPerPagina = 6;
            int paginaCorrente = 1;

            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isEmpty()) {
                try { paginaCorrente = Integer.parseInt(pageParam); } catch (NumberFormatException e) {}
            }

            int totalProducts = tuttiProdotti.size();
            int totalPages = (int) Math.ceil((double) totalProducts / prodottiPerPagina);

            if (paginaCorrente > totalPages && totalPages > 0) paginaCorrente = totalPages;
            if (paginaCorrente < 1) paginaCorrente = 1;

            int startIndex = (paginaCorrente - 1) * prodottiPerPagina;
            int endIndex = Math.min(startIndex + prodottiPerPagina, totalProducts);

            List<Strumento> prodottiPaginati = new ArrayList<>();
            if (startIndex < totalProducts) {
                prodottiPaginati = tuttiProdotti.subList(startIndex, endIndex);
            }

            request.setAttribute("listaProdotti", prodottiPaginati);
            request.setAttribute("currentPage", paginaCorrente);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("viewUrl", "catalogo");

            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel caricamento del catalogo", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // --- METODO 2: MOSTRA IL DETTAGLIO DEL SINGOLO PRODOTTO ---
    public static void viewDettaglio(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            // 1. Recupera l'ID del prodotto dall'URL (es. ?id=5)
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                int id = Integer.parseInt(idParam);

                // 2. Cerca il prodotto nel database
                Strumento strumento = strumentoDAO.findById(id);

                // 3. Invia il prodotto alla JSP
                request.setAttribute("strumento", strumento);

                // 4. Dice al Dispatcher quale pagina aprire
                request.setAttribute("viewUrl", "dettaglio");
            }

            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel caricamento del dettaglio prodotto", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}