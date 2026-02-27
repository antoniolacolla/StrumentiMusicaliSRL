// Package relativo alle implementazioni concrete del Livello Dati (DAO) tramite JDBC su MySQL
package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

// Importazioni core di Java SQL per la manipolazione fisica del database
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

// Importazione delle interfacce pubbliche del pattern DAO
import com.Strumentimusicali.model.dao.*;

/**
 * Concrete Factory per la famiglia di DAO basati su MySQL.
 * Implementa il pattern Abstract Factory.
 * Il suo compito è governare il ciclo di vita della connessione (Apertura, Chiusura)
 * e gestire i confini transazionali (Commit, Rollback) per tutti i DAO da essa generati.
 */
public class MySQLJDBCDAOFactory extends DAOFactory {

    // Parametri di configurazione (eventuali credenziali o stringhe passate dal chiamante)
    private Map factoryParameters;

    /* * ====================================================================
     * RISORSA CONDIVISA (Lo stato transazionale)
     * Questa variabile mantiene la singola connessione JDBC.
     * Tutti i DAO generati da QUESTA specifica Factory riceveranno questo stesso oggetto.
     * ==================================================================== */
    private Connection connection;

    /**
     * Costruttore: inizializza la Factory con i parametri di contesto.
     */
    public MySQLJDBCDAOFactory(Map factoryParameters) {
        this.factoryParameters = factoryParameters;
    }

    /* * ====================================================================
     * FASE 1: APERTURA TRANSAZIONE (Inizio dell'Atomicita')
     * ==================================================================== */
    @Override
    public void beginTransaction() {
        try {
            /* * Acquisizione della risorsa.
             * Utilizza un ConnectionManager (tipicamente basato su un Connection Pool come HikariCP
             * o sul DriverManager nativo) per farsi assegnare un tunnel TCP/IP verso MySQL.
             */
            this.connection = ConnectionManager.getConnection();

            /* * DISABILITAZIONE DELL'AUTOCOMMIT (Cruciale per i sistemi Enterprise)
             * Di default, JDBC esegue il commit istantaneo per ogni singola query (autocommit=true).
             * Settandolo a "false", apriamo formalmente una "Finestra Transazionale".
             * Nessuna query successiva verrà scritta permanentemente sul disco fino all'esplicita chiamata di commit().
             * Questo garantisce l'Atomicità (la 'A' del paradigma ACID).
             */
            this.connection.setAutoCommit(false);

        } catch (SQLException e) {
            // Exception Translation: isola il chiamante dalle specificità di JDBC
            throw new RuntimeException("Impossibile avviare la transazione sul database", e);
        }
    }

    /* * ====================================================================
     * FASE 2: CONSOLIDAMENTO (Commit)
     * ==================================================================== */
    @Override
    public void commitTransaction() {
        try {
            // Forza il motore relazionale (es. InnoDB) a rendere permanenti e visibili tutte le scritture pendenti
            this.connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Errore durante il commit della transazione", e);
        }
    }

    /* * ====================================================================
     * FASE 3: ANNULLAMENTO (Rollback in caso di eccezione)
     * ==================================================================== */
    @Override
    public void rollbackTransaction() {
        try {
            /* * Se il Controller ha incontrato un errore (es. la riga 2 di un dettaglio ordine fallisce),
             * invoca il rollback. Il DBMS scarterà l'intera coda di scritture pendenti,
             * ripristinando lo stato del database al momento esatto del beginTransaction().
             */
            this.connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("Fallimento critico durante il rollback", e);
        }
    }

    /* * ====================================================================
     * FASE 4: CLEANUP (Prevenzione Connection Leak)
     * ==================================================================== */
    @Override
    public void closeTransaction() {
        try {
            // Controllo null-safe per evitare NullPointerException
            if (this.connection != null) {
                /* * Chiude la connessione o (in caso di Connection Pooling) la restituisce al pool.
                 * Dimenticare questa riga manderebbe il server in crash "Too many connections"
                 * nel giro di pochissime ore di utilizzo in produzione.
                 */
                this.connection.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore in fase di rilascio connessione JDBC", e);
        }
    }

    /* * ====================================================================
     * METODI CREAZIONALI DELLA FACTORY (Factory Methods)
     * Iniettano la dipendenza (Dependency Injection) della connessione nei DAO.
     * ==================================================================== */

    @Override
    public UtenteDAO getUtenteDAO() {
        return new UtenteDAOMySQLJDBCImpl(connection);
    }

    @Override
    public StrumentoDAO getStrumentoDAO() {
        return new StrumentoDAOMySQLJDBCImpl(connection);
    }

    @Override
    public OrdineDAO getOrdineDAO() {
        return new OrdineDAOMySQLJDBCImpl(connection);
    }

    @Override
    public AdminkeyDAO getAdminkeyDAO() {
        return new AdminkeyDAOMySQLJDBCImpl(connection);
    }

    /* * ====================================================================
     * PROGRAMMAZIONE DIFENSIVA (Fail-Fast)
     * ==================================================================== */
    @Override
    public CarrelloDAO getCarrelloDAO() {
        /* * Coerentemente con la scelta architetturale Client-Side State Management,
         * il database MySQL NON DEVE mai gestire il carrello degli utenti.
         * Se un Controller sbagliasse Factory, il sistema esploderebbe immediatamente.
         */
        throw new UnsupportedOperationException("Il carrello non utilizza MySQL. Utilizzare la CookieDAOFactory.");
    }
}