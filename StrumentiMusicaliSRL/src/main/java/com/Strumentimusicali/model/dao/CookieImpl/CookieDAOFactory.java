// Package relativo alle implementazioni concrete del Livello Dati (DAO) basate su Cookie
package com.Strumentimusicali.model.dao.CookieImpl;

// Importazione delle interfacce pubbliche del pattern DAO
import com.Strumentimusicali.model.dao.*;

// Importazione delle API Jakarta per la manipolazione del protocollo HTTP
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Strutture dati
import java.util.Map;

/**
 * Concrete Factory per la famiglia di DAO basati su Cookie HTTP.
 * Implementa il pattern Abstract Factory derivando dalla classe base DAOFactory.
 * Si occupa di istanziare gli oggetti di accesso ai dati (DAO) che operano
 * esclusivamente lato Client, senza alcuna connessione JDBC.
 */
public class CookieDAOFactory extends DAOFactory {

    /* * ====================================================================
     * VARIABILI DI STATO E CONTESTO
     * Al contrario di una Factory JDBC che manterrebbe una stringa di connessione
     * o un Connection Pool, questa Factory necessita del contesto HTTP.
     * ==================================================================== */
    private Map factoryParameters;
    private HttpServletRequest request;
    private HttpServletResponse response;

    /**
     * Costruttore: riceve una Mappa di parametri generici.
     * L'uso di una Map (Object/Object) è una scelta architetturale che permette
     * alla Factory Astratta di accettare parametri eterogenei senza rompere la firma:
     * MySQL riceverà credenziali, i Cookie riceveranno request/response.
     */
    public CookieDAOFactory(Map factoryParameters) {
        this.factoryParameters = factoryParameters;
    }

    /* * ====================================================================
     * ADATTAMENTO DEL CONTRATTO TRANSAZIONALE (Polimorfismo)
     * ==================================================================== */
    @Override
    public void beginTransaction() {
        try {
            /* * I Cookie non supportano le transazioni ACID (non esiste un "commit" per i cookie).
             * Sfruttiamo questo metodo dell'interfaccia come hook di inizializzazione
             * per estrarre la request e la response dalla Mappa dei parametri passata dal Controller.
             * Il casting esplicito converte gli Object generici nei tipi HTTP richiesti.
             */
            this.request = (HttpServletRequest) factoryParameters.get("request");
            this.response = (HttpServletResponse) factoryParameters.get("response");
        } catch (Exception e) {
            throw new RuntimeException("Errore nell'inizializzazione del contesto Cookie", e);
        }
    }

    /* * Implementazioni "Dummy" (Vuote).
     * Poiché la superclasse DAOFactory impone la presenza di questi metodi (Contratto),
     * ma i Cookie non prevedono fasi di commit o rollback, i metodi vengono sovrascritti
     * con corpi vuoti. Questo è un compromesso accettabile per mantenere l'uniformità dell'interfaccia.
     */
    @Override public void commitTransaction() {}
    @Override public void rollbackTransaction() {}
    @Override public void closeTransaction() {}


    /* * ====================================================================
     * METODI CREAZIONALI DELLA FACTORY (Factory Methods)
     * ==================================================================== */

    /**
     * Istanzia e restituisce il DAO per la gestione dell'identità utente via Cookie (Ricordami).
     */
    @Override
    public UtenteDAO getUtenteDAO() {
        return new UtenteDAOCookieImpl(request, response);
    }

    /**
     * Istanzia e restituisce il DAO per la gestione del carrello persistente lato client.
     */
    @Override
    public CarrelloDAO getCarrelloDAO() {
        return new CarrelloDAOCookieImpl(request, response);
    }


    /* * ====================================================================
     * PROGRAMMAZIONE DIFENSIVA (Fail-Fast)
     * ==================================================================== */

    /* * Per questioni di sicurezza, limiti dimensionali dei Cookie (max 4KB)
     * e logica di business, entità complesse come Strumenti, Ordini e Chiavi Admin
     * NON DEVONO MAI essere salvate nel browser dell'utente.
     * Invece di ritornare "null" (che causerebbe pericolosi NullPointerException a valle),
     * il sistema lancia immediatamente una UnsupportedOperationException (approccio Fail-Fast).
     */
    @Override
    public StrumentoDAO getStrumentoDAO() {
        throw new UnsupportedOperationException("Il catalogo strumenti non è supportato dai Cookie");
    }

    @Override
    public OrdineDAO getOrdineDAO() {
        throw new UnsupportedOperationException("La persistenza degli ordini non è supportata dai Cookie");
    }

    @Override
    public AdminkeyDAO getAdminkeyDAO() {
        throw new UnsupportedOperationException("Le chiavi di sicurezza non sono supportate dai Cookie");
    }
}