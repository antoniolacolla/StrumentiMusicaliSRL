// Definizione del package: implementazione fisica del Livello DAO per MySQL
package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

// Importazione delle librerie core di Java per la connessione ai database relazionali (JDBC API)
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Importazione dell'interfaccia DAO astratta e del Data Transfer Object (DTO)
import com.Strumentimusicali.model.dao.AdminkeyDAO;
import com.Strumentimusicali.model.mo.Adminkey;

/**
 * Implementazione concreta del DAO per l'entità Adminkey (Chiave di sicurezza).
 * Questa classe utilizza il driver JDBC per tradurre le chiamate ai metodi Java
 * in query SQL native, eseguite direttamente sul database MySQL.
 */
public class AdminkeyDAOMySQLJDBCImpl implements AdminkeyDAO {

    /* * ====================================================================
     * VARIABILE DI CONTESTO (La Connessione JDBC)
     * ==================================================================== */
    // Rappresenta il tunnel di comunicazione fisico con il database MySQL
    Connection conn;

    /**
     * Costruttore: implementa una forma base di Dependency Injection (Iniezione delle Dipendenze).
     * Il DAO NON apre mai la connessione da solo (es. non chiama DriverManager.getConnection).
     * Riceve la connessione già aperta e validata dalla DAOFactory.
     */
    public AdminkeyDAOMySQLJDBCImpl(Connection conn) {
        this.conn = conn;
    }

    /* * ====================================================================
     * AZIONE: CREAZIONE (C - Create del paradigma CRUD)
     * ==================================================================== */
    @Override
    public Adminkey create(String key) {
        // 1. Istanziazione e popolamento del Model Object (DTO)
        Adminkey adminkey = new Adminkey();
        adminkey.setKey(key);

        try {
            /* * 2. PREPARAZIONE DELLA QUERY (PreparedStatement)
             * Utilizza la sintassi parametrizzata (il punto interrogativo '?').
             * I backtick (`) attorno alla parola `key` sono necessari perché 'key'
             * è una parola riservata in MySQL.
             */
            String sql = "INSERT INTO adminkey (`key`) VALUES (?)";

            // Richiede al driver JDBC di pre-compilare la query
            PreparedStatement ps = conn.prepareStatement(sql);

            // 3. BINDING DEL PARAMETRO
            // Sostituisce il primo (e unico) '?' con il valore effettivo della stringa
            ps.setString(1, adminkey.getKey());

            // 4. ESECUZIONE
            // executeUpdate() si usa per istruzioni DML (INSERT, UPDATE, DELETE) che modificano lo stato del DB
            ps.executeUpdate();

        } catch(SQLException e) {
            /* * EXCEPTION TRANSLATION (Traduzione dell'Eccezione)
             * Cattura un'eccezione "Checked" (SQLException) e la rilancia come "Unchecked" (RuntimeException).
             * Questo previene l'inquinamento dell'interfaccia DAO con librerie specifiche di SQL.
             */
            throw new RuntimeException(e);
        }

        // Ritorna l'oggetto appena persistito
        return adminkey;
    }

    /* * ====================================================================
     * AZIONE: AGGIORNAMENTO (U - Update del paradigma CRUD)
     * ==================================================================== */
    @Override
    public void update(Adminkey adminkey) {
        try {
            /* * Esecuzione di una query di UPDATE.
             * Poiché la tabella `adminkey` funge da tabella di configurazione globale
             * (contiene un solo record logico), non è necessaria la clausola WHERE.
             * La query sovrascriverà l'intera tabella con la nuova chiave.
             */
            String sql = "UPDATE adminkey SET `key` = ?";
            PreparedStatement ps = conn.prepareStatement(sql);

            // Applica l'escaping automatico sul nuovo valore
            ps.setString(1, adminkey.getKey());
            ps.executeUpdate();

        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /* * ====================================================================
     * AZIONE: LETTURA (R - Read del paradigma CRUD)
     * ==================================================================== */
    @Override
    public String Checkkey() {
        try {
            /* * Query di SELECT con ottimizzazione.
             * Il LIMIT 1 ordina al motore relazionale di interrompere la scansione
             * non appena trova la prima occorrenza, massimizzando le performance.
             */
            String sql = "SELECT `key` FROM adminkey LIMIT 1";
            PreparedStatement ps = conn.prepareStatement(sql);

            /* * TRY-WITH-RESOURCES (Gestione automatica della memoria)
             * Il ResultSet è un cursore che punta alla memoria del database.
             * Inserendolo tra parentesi nel try, Java garantisce la sua chiusura (rs.close())
             * in automatico al termine del blocco, prevenendo memory leak.
             */
            try (ResultSet rs = ps.executeQuery()) {
                // rs.next() sposta il cursore sulla prima riga restituita (se esiste)
                if (rs.next()) {
                    // Estrae il dato decodificando la colonna 'key' in una Stringa Java
                    return rs.getString("key");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        // Se la tabella è vuota, ritorna null in modo sicuro
        return null;
    }
}