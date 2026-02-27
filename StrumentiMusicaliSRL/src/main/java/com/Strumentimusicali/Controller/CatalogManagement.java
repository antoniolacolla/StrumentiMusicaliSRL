// Definizione del package
package com.Strumentimusicali.Controller;

// Importazioni base per la gestione delle richieste/risposte HTTP
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Importazioni per l'architettura di persistenza (Pattern DAO e Abstract Factory)
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.StrumentoDAO;
import com.Strumentimusicali.model.mo.Strumento;

// Importazioni dei servizi di configurazione e logging
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

// Importazioni classi utility di Java (Liste, Comparatori, Stream e Logging)
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

/**
 * Controller dedicato alla gestione del Catalogo Prodotti.
 * Implementa logiche di Business complesse come il filtraggio,
 * l'ordinamento dinamico e l'algoritmo di paginazione dei risultati.
 */
public class CatalogManagement {

    /* * Costante che definisce la granularità della paginazione.
     * Hardcodare questo valore in una costante (anziché spargerlo nel codice)
     * segue il principio dei "Magic Numbers", facilitando la manutenibilità.
     */
    private static final int ITEMS_PER_PAGE = 9;

    /* * ====================================================================
     * 1. AZIONE: MOSTRA IL CATALOGO (Con Filtri, Ordinamento e Paginazione)
     * ==================================================================== */
    public static void viewCatalogo(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            // Ottenimento della connessione tramite l'Abstract Factory e avvio transazione
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            /* * FASE 1: DATA RETRIEVAL
             * Recupera l'intero dataset dei prodotti dal database.
             */
            List<Strumento> tuttiProdotti = strumentoDAO.findAll();

            /* * FASE 2: FILTRAGGIO LOGICO (Business Rule)
             * Utilizza la Java Stream API per filtrare la collezione in memoria.
             * Rimuove dalla visualizzazione tutti i prodotti che l'admin ha contrassegnato come disattivati (Soft Delete).
             */
            tuttiProdotti = tuttiProdotti.stream()
                    .filter(Strumento::isAttivo)
                    .collect(Collectors.toList());

            /* * FASE 3: RICERCA TESTUALE
             * Estrae l'eventuale stringa di ricerca inserita dall'utente nel form (metodo GET).
             */
            String search = request.getParameter("search");
            // Controllo null-safe e rimozione spazi vuoti
            if (search != null && !search.trim().isEmpty()) {
                // Normalizza la stringa in minuscolo per una ricerca case-insensitive
                String keyword = search.toLowerCase().trim();

                // Applica un nuovo filtro Stream: mantiene solo i prodotti in cui
                // il nome o la marca contengono la sottostringa cercata
                tuttiProdotti = tuttiProdotti.stream()
                        .filter(s -> s.getNome().toLowerCase().contains(keyword) ||
                                s.getMarca().toLowerCase().contains(keyword))
                        .collect(Collectors.toList());

                // Riassegna la query alla request per mantenere valorizzato il campo input nella JSP
                request.setAttribute("searchQuery", search);
            }

            /* * FASE 4: ORDINAMENTO DINAMICO (Sorting)
             * Verifica se l'utente ha selezionato un criterio di ordinamento dalla select.
             */
            String sort = request.getParameter("sort");
            if (sort != null) {
                // Sfrutta i metodi Comparator introdotti in Java 8 per un ordinamento elegante e performante
                switch (sort) {
                    case "prezzo_asc": tuttiProdotti.sort(Comparator.comparingDouble(Strumento::getPrezzo)); break;
                    case "prezzo_desc": tuttiProdotti.sort(Comparator.comparingDouble(Strumento::getPrezzo).reversed()); break;
                    case "nome_asc": tuttiProdotti.sort(Comparator.comparing(Strumento::getNome)); break;
                    case "nome_desc": tuttiProdotti.sort(Comparator.comparing(Strumento::getNome).reversed()); break;
                }
                // Salva il criterio attuale per mantenere selezionata l'opzione corretta nella JSP
                request.setAttribute("currentSort", sort);
            }

            /* * FASE 5: ALGORITMO DI PAGINAZIONE
             * Previene l'invio massivo di dati al client (es. 10.000 record in una volta),
             * che causerebbe il blocco del browser.
             */
            int currentPage = 1; // Pagina di default
            if (request.getParameter("page") != null) {
                currentPage = Integer.parseInt(request.getParameter("page"));
            }

            int totalItems = tuttiProdotti.size();
            // Calcola il totale delle pagine matematicamente: arrotonda per eccesso (es. 10 item / 9 = 1.1 -> 2 pagine)
            int totalPages = (int) Math.ceil((double) totalItems / ITEMS_PER_PAGE);

            // Calcola l'indice di partenza e di fine per effettuare il "taglio" (slice) della lista
            int start = (currentPage - 1) * ITEMS_PER_PAGE;
            int end = Math.min(start + ITEMS_PER_PAGE, totalItems);

            // Crea una sottolista estraendo solo i 9 elementi di pertinenza della pagina corrente
            List<Strumento> prodottiPaginati = new ArrayList<>();
            if (start < totalItems) {
                prodottiPaginati = tuttiProdotti.subList(start, end);
            }

            /* * FASE 6: DISPATCH ALLA VIEW
             * Inserisce gli attributi elaborati nel contesto della Request
             * affinché la JSP possa estrarli tramite Expression Language (EL).
             */
            request.setAttribute("listaProdotti", prodottiPaginati);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("viewUrl", "catalogo");

            // Chiude la transazione in sola lettura
            daoFactory.commitTransaction();

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel catalogo", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }

    /* * ====================================================================
     * 2. AZIONE: MOSTRA IL DETTAGLIO DI UN SINGOLO PRODOTTO
     * ==================================================================== */
    public static void viewDettaglio(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            // Estrae l'ID del prodotto passato in querystring (es. ?id=5)
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                // Richiede al DAO l'estrazione puntuale del singolo record
                Strumento strumento = daoFactory.getStrumentoDAO().findById(Integer.parseInt(idParam));
                // Lo inietta nella request per la pagina di dettaglio
                request.setAttribute("strumento", strumento);
            }

            request.setAttribute("viewUrl", "dettaglio");
            daoFactory.commitTransaction();

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel caricamento del dettaglio prodotto", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}