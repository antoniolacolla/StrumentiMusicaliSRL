package com.Strumentimusicali.model.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {

    // --- ATTENZIONE: INSERISCI I TUOI DATI QUI ---

    // 1. Inserisci il nome esatto del tuo database
    private static final String DB_URL = "jdbc:mysql://localhost:3306/strumenti_musicali_srl";

    // 2. Inserisci il tuo username di MySQL (sul Mac di solito è "root")
    private static final String DB_USER = "root";

    // 3. Inserisci la password che usi per DBeaver/Workbench
    private static final String DB_PASS = "antolac2002";

    // --- FINE DATI ---

    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";


    public static Connection getConnection() throws SQLException {
        try {
            // 1. Carica il driver
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("--- ERRORE FATALE ---");
            System.err.println("Driver MySQL (file .jar) NON TROVATO.");
            System.err.println("Assicurati che 'mysql-connector-j-XX.jar' sia in WEB-INF/lib");
            System.err.println("---------------------");
            e.printStackTrace();
            throw new SQLException("Driver non trovato", e);
        }

        try {
            // 2. Tenta di stabilire la connessione
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (SQLException e) {
            System.err.println("--- ERRORE FATALE ---");
            System.err.println("Connessione al DB FALLITA. Controlla URL, User e Password.");
            System.err.println("URL: " + DB_URL);
            System.err.println("User: " + DB_USER);
            System.err.println("---------------------");
            e.printStackTrace();
            throw e; // Lancia l'eccezione per far fallire la servlet
        }
    }
}