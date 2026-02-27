package com.Strumentimusicali.services.config;

import java.util.Calendar;
import java.util.logging.Level;
import com.Strumentimusicali.model.dao.DAOFactory;

/**
 * Classe che gestisce la configurazione globale dell'applicazione.
 * Contiene costanti usate in tutto il progetto per la connessione al DB e il Logging.
 */
public class Configuration {

    /* --- CONFIGURAZIONE DATABASE --- */
    // Definiamo quale implementazione DAO usare di default (MySQL)
    public static final String DAO_IMPL = DAOFactory.MYSQLJDBCIMPL;
    public static final String DATABASE_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Ottiene dinamicamente il fuso orario del server per evitare errori con le date nel DB
    public static final String SERVER_TIMEZONE = Calendar.getInstance().getTimeZone().getID();

    // URL completo per la connessione a MySQL (Include timezone e disabilita SSL per l'ambiente locale)
    public static final String DATABASE_URL = "jdbc:mysql://localhost:3306/strumenti_musicali_srl?user=root&password=antolac2002&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=" + SERVER_TIMEZONE;

    /* --- CONFIGURAZIONE SESSIONE E COOKIE --- */
    public static final String COOKIE_IMPL = DAOFactory.COOKIEIMPL;

    /* --- CONFIGURAZIONE LOGGER (Gestione degli Errori) --- */
    public static final String GLOBAL_LOGGER_NAME = "StrumentiMusicaliLog";

    // Usando "%t" il file di log verrà salvato nella cartella dei file temporanei del PC,
    // evitando così errori legati a percorsi inesistenti (es. C:/temp/...)
    public static final String GLOBAL_LOGGER_FILE = "%t/strumenti_log.txt";

    // Livello di registrazione: ALL significa che registra sia informazioni che errori gravi
    public static final Level GLOBAL_LOGGER_LEVEL = Level.ALL;
}