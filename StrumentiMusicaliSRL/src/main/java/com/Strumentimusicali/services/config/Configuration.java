package com.Strumentimusicali.services.config;

import java.util.Calendar;
import java.util.logging.Level;
import com.Strumentimusicali.model.dao.DAOFactory;

public class Configuration {

    /* Configurazione database */
    public static final String DAO_IMPL = DAOFactory.MYSQLJDBCIMPL;
    public static final String DATABASE_DRIVER = "com.mysql.cj.jdbc.Driver";
    public static final String SERVER_TIMEZONE = Calendar.getInstance().getTimeZone().getID();

    // URL del database aggiornato
    public static final String DATABASE_URL = "jdbc:mysql://localhost:3306/strumenti_musicali_srl?user=root&password=antolac2002&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=" + SERVER_TIMEZONE;

    /* Session Configuration */
    public static final String COOKIE_IMPL = DAOFactory.COOKIEIMPL;

    /* Logger Configuration */
    public static final String GLOBAL_LOGGER_NAME = "StrumentiMusicaliLog";

    // USIAMO %t COSI' CREA IL LOG NELLA CARTELLA TEMP DEL PC ED EVITIAMO ERRORI DI PERCORSO INESISTENTE
    public static final String GLOBAL_LOGGER_FILE = "%t/strumenti_log.txt";

    public static final Level GLOBAL_LOGGER_LEVEL = Level.ALL;
}