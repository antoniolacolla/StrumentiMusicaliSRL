package com.Strumentimusicali.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import com.Strumentimusicali.model.mo.*;
import com.Strumentimusicali.model.dao.*;
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class AdminManagement {

    // Sicurezza: verifica se l'utente è admin
    private static boolean isAdmin(HttpServletRequest request) {
        Utente utente = (Utente) request.getSession().getAttribute("utenteLoggato");
        return utente != null && "admin".equals(utente.getRuolo());
    }

    // 1. DASHBOARD
    public static void dashboard(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();
            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();

            List<Utente> listaUtenti = utenteDAO.findAll();
            Map<Integer, Integer> conteggioOrdini = new HashMap<>();

            for (Utente u : listaUtenti) {
                conteggioOrdini.put(u.getId(), ordineDAO.trovaPerIdUtente(u.getId()).size());
            }

            request.setAttribute("listaUtenti", listaUtenti);
            request.setAttribute("conteggioOrdini", conteggioOrdini);
            request.setAttribute("viewUrl", "admin_dashboard");

            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore dashboard admin", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // 2. GESTIONE ORDINI
    public static void gestioneOrdine(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            long idOrdine = Long.parseLong(request.getParameter("idOrdine"));
            String nuovoStato = request.getParameter("nuovoStato");

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            OrdineDAO ordineDAO = daoFactory.getOrdineDAO();
            Ordine ordine = ordineDAO.trovaPerId(idOrdine);

            if (ordine != null) {
                ordine.setStato(nuovoStato);
                ordineDAO.aggiorna(ordine);
                request.getSession().setAttribute("messaggio", "Stato ordine aggiornato!");
            }
            daoFactory.commitTransaction();

            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=AdminManagement.dashboard");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore gestione ordine", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // 3. GESTIONE UTENTI
    public static void gestioneUtente(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            int utenteId = Integer.parseInt(request.getParameter("utenteId"));
            String action = request.getParameter("action");

            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            UtenteDAO utenteDAO = daoFactory.getUtenteDAO();
            Utente utente = utenteDAO.findById(utenteId);

            if (utente != null && utente.getId() != 1) { // L'admin principale non si tocca
                switch (action) {
                    case "blocca": utente.setBloccato(true); break;
                    case "sblocca": utente.setBloccato(false); break;
                    case "promuovi": utente.setRuolo("admin"); break;
                    case "demuovi": utente.setRuolo("cliente"); break;
                }
                utenteDAO.update(utente);
            }
            daoFactory.commitTransaction();

            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=AdminManagement.dashboard");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore gestione utente", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // 4. GESTIONE PRODOTTI (NUOVO - Sostituisce GestioneProdottoServlet)
    public static void gestioneProdotto(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;

        DAOFactory daoFactory = null;
        try {
            String idParam = request.getParameter("id");
            String nome = request.getParameter("nome");
            String marca = request.getParameter("marca");
            String categoria = request.getParameter("categoria");
            String descrizione = request.getParameter("descrizione");
            double prezzo = Double.parseDouble(request.getParameter("prezzo"));
            int quantitaDisponibile = Integer.parseInt(request.getParameter("quantitaDisponibile"));
            boolean inVetrina = request.getParameter("inVetrina") != null;

            // --- GESTIONE UPLOAD IMMAGINE ---
            Part filePart = request.getPart("immagine");
            String fileName = (filePart != null) ? filePart.getSubmittedFileName() : "";
            String urlImmagineDaSalvare = "";

            if (fileName != null && !fileName.isEmpty()) {
                // Nuova immagine caricata
                String uploadPath = request.getServletContext().getRealPath("/images");
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                filePart.write(uploadPath + File.separator + fileName);
                urlImmagineDaSalvare = "images/" + fileName;
            } else {
                // Nessuna nuova immagine, riutilizziamo quella vecchia
                urlImmagineDaSalvare = request.getParameter("urlImmagineEsistente");
            }

            // --- SALVATAGGIO NEL DATABASE ---
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            if (idParam != null && !idParam.isEmpty()) {
                // Modalità AGGIORNAMENTO
                Strumento strumento = strumentoDAO.findById(Integer.parseInt(idParam));
                if (strumento != null) {
                    strumento.setNome(nome);
                    strumento.setMarca(marca);
                    strumento.setCategoria(categoria);
                    strumento.setDescrizione(descrizione);
                    strumento.setPrezzo(prezzo);
                    strumento.setQuantitaDisponibile(quantitaDisponibile);
                    strumento.setInVetrina(inVetrina);
                    strumento.setUrlImmagine(urlImmagineDaSalvare);
                    strumentoDAO.update(strumento);
                }
            } else {
                // Modalità INSERIMENTO NUOVO
                strumentoDAO.create(nome, marca, categoria, descrizione, prezzo, quantitaDisponibile, urlImmagineDaSalvare, inVetrina);
            }

            daoFactory.commitTransaction();

            request.getSession().setAttribute("messaggio", "Prodotto salvato con successo!");
            response.sendRedirect(request.getContextPath() + "/Dispatcher?controllerAction=CatalogManagement.viewCatalogo");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore gestione prodotto", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Mostra la lista degli ordini per l'admin
    public static void ordini(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;
        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            request.setAttribute("listaOrdini", daoFactory.getOrdineDAO().trovaTutti());
            request.setAttribute("viewUrl", "admin_ordini");
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Mostra il catalogo per l'admin
    public static void catalogo(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;
        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            request.setAttribute("listaProdotti", daoFactory.getStrumentoDAO().findAll());
            request.setAttribute("viewUrl", "admin_catalogo");
            daoFactory.commitTransaction();
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    // Mostra la pagina per aggiungere/modificare un prodotto
    public static void viewGestioneProdotto(HttpServletRequest request, HttpServletResponse response) {
        if (!isAdmin(request)) return;
        DAOFactory daoFactory = null;
        try {
            String idParam = request.getParameter("id");
            if (idParam != null) {
                daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
                daoFactory.beginTransaction();
                request.setAttribute("prodotto", daoFactory.getStrumentoDAO().findById(Integer.parseInt(idParam)));
                daoFactory.commitTransaction();
            }
            request.setAttribute("viewUrl", "admin_gestione_prodotto");
        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}