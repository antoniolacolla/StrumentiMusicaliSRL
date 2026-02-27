// Package del livello DAO
package com.Strumentimusicali.model.dao;

// Importazioni core di Java per la gestione della connessione SQL (JDBC)
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestore fisico della connessione al database.
 * Ha la singola responsabilità di instaurare il tunnel TCP/IP verso il server MySQL
 * utilizzando il driver JDBC e le credenziali di sistema.
 */
public class ConnectionManager {

    /* * ====================================================================
     * PARAMETRI DI CONNESSIONE (Hardcoded per l'ambiente di sviluppo)
     * In un ambiente di produzione (Enterprise), questi dati verrebbero
     * estratti da variabili d'ambiente o da un file .properties criptato.
     * ==================================================================== */
    // URL JDBC: Specifica il protocollo (jdbc), il DBMS (mysql), l'host, la porta e il nome del database
    private static final String DB_URL = "jdbc:mysql://localhost:3306/strumenti_musicali_srl";
    private static final String DB_USER = "root";           // Utente di default XAMPP/MySQL
    private static final String DB_PASS = "antolac2002";    // Password di amministrazione

    // Nome della classe (Fully Qualified Name) del driver ufficiale MySQL
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    /* * ====================================================================
     * METODO FACTORY PER LA CONNESSIONE
     * ==================================================================== */
    /**
     * Metodo statico che fornisce una connessione attiva al database.
     * Solleva SQLException delegando la gestione dell'errore ai livelli superiori.
     */
    public static Connection getConnection() throws SQLException {
        try {
            /* * 1. CARICAMENTO DINAMICO DEL DRIVER JDBC
             * La reflection (Class.forName) forza la JVM a caricare in memoria la classe
             * del driver MySQL. Nel momento in cui la classe viene caricata, esegue un
             * blocco 'static' interno che registra automaticamente il driver presso il DriverManager di Java.
             */
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            // Gestione di un errore critico di configurazione (es. file .jar di MySQL mancante nel classpath)
            System.err.println("--- ERRORE FATALE ---");
            System.err.println("Driver MySQL (.jar) NON TROVATO.");
            System.err.println("Assicurati di aver aggiunto la libreria nel progetto.");
            throw new SQLException("Driver non trovato", e);
        }

        try {
            /* * 2. ISTANZIAZIONE DELLA CONNESSIONE
             * Il DriverManager analizza l'URL ("jdbc:mysql://...") e seleziona il driver
             * corretto (tra quelli registrati) per instaurare la connessione di rete fisica.
             */
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (SQLException e) {
            // Gestione dell'errore di rete (es. Server MySQL spento o credenziali errate)
            System.err.println("--- ERRORE DI CONNESSIONE AL DATABASE ---");
            System.err.println("Controlla che MySQL (XAMPP/MAMP) sia acceso e le credenziali siano corrette.");
            throw e; // Rilancia l'eccezione affinché il Controller possa eseguire il rollback o mostrare un errore
        }
    }
}