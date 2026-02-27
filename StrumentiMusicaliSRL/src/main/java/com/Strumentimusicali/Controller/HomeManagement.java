// Definizione del package: collocazione architetturale nel livello Controller
package com.Strumentimusicali.Controller;

// Importazione delle librerie Jakarta EE per il passaggio dello stato HTTP
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Importazione dei pattern architetturali del Livello Dati
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.StrumentoDAO;

// Importazione dei servizi trasversali (Configurazione d'ambiente e Logging)
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;

// Utility standard di Java per i livelli di gravità degli errori
import java.util.logging.Level;

/**
 * Controller per la gestione della Landing Page (Vetrina/Homepage).
 * Il suo unico compito è estrarre i prodotti in evidenza e instradare l'utente.
 */
public class HomeManagement {

    /* * ====================================================================
     * AZIONE: VISUALIZZAZIONE DELLA HOMEPAGE
     * Metodo statico richiamato dal Dispatcher all'accesso alla root del sito ("/").
     * ==================================================================== */
    public static void view(HttpServletRequest request, HttpServletResponse response) {

        // Inizializzazione della variabile a null per garantirne la visibilità nel blocco finally
        DAOFactory daoFactory = null;

        try {
            /* * FASE 1: INIZIALIZZAZIONE DELLE RISORSE
             * Si richiede all'Abstract Factory l'istanza corretta per l'accesso ai dati (MySQL).
             */
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);

            /* * Apertura della transazione: acquisisce una connessione dal ConnectionManager
             * e disabilita l'autocommit per garantire il controllo manuale del flusso.
             */
            daoFactory.beginTransaction();

            /* * FASE 2: DATA RETRIEVAL TRAMITE DAO
             * Si delega la logica di estrazione all'interfaccia StrumentoDAO.
             * Il Controller ignora totalmente l'implementazione fisica (SQL).
             */
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            /* * FASE 3: POPOLAMENTO DEL MODELLO
             * Richiama un metodo di business specifico (findInVetrina) che interroga il DB
             * per recuperare ESCLUSIVAMENTE gli strumenti flaggati come "inVetrina = true".
             * Il risultato (List<Strumento>) viene incapsulato direttamente nella request
             * per renderlo disponibile al livello di Presentazione (JSP).
             */
            request.setAttribute("vetrina", strumentoDAO.findInVetrina());

            /* * FASE 4: CHIUSURA DELLA TRANSAZIONE
             * Poiché si tratta di un'operazione di sola lettura (SELECT), il commit
             * non esegue scritture, ma serve a chiudere formalmente la transazione
             * rilasciando eventuali lock a livello di database.
             */
            daoFactory.commitTransaction();

            /* * FASE 5: DISPATCHING ALLA VIEW
             * Segnala al Front Controller (Dispatcher) quale vista JSP generare.
             * "index" corrisponderà a "jsp/index.jsp".
             */
            request.setAttribute("viewUrl", "index");

        } catch (Exception e) {
            /* * GESTIONE DELLE ECCEZIONI
             * Se si verifica un'anomalia (es. database irraggiungibile), si esegue il rollback.
             */
            if (daoFactory != null) daoFactory.rollbackTransaction();

            // L'errore viene tracciato silenziosamente sul server tramite il Singleton LogService
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore caricamento Homepage", e);

            /* * Nota architetturale: in caso di errore non stiamo sovrascrivendo la "viewUrl".
             * Il Dispatcher, trovandola eventualmente nulla (o gestendo lui stesso l'eccezione),
             * potrebbe reindirizzare a una pagina d'errore o sollevare una ServletException.
             */
        } finally {
            /* * CLEANUP DELLE RISORSE
             * Indipendentemente dal successo o dal fallimento, garantiamo la chiusura
             * della connessione JDBC (prevenzione dei Connection Leak).
             */
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}