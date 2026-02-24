package com.Strumentimusicali.services.logservice;

import java.io.IOException;
import java.util.logging.*;
import com.Strumentimusicali.services.config.Configuration;

public class LogService {

    private static Logger applicationLogger;

    private LogService() {
    }

    public static Logger getApplicationLogger() {
        SimpleFormatter formatterTxt;
        Handler fileHandler;

        try {
            if (applicationLogger == null) {
                applicationLogger = Logger.getLogger(Configuration.GLOBAL_LOGGER_NAME);
                fileHandler = new FileHandler(Configuration.GLOBAL_LOGGER_FILE, true);
                formatterTxt = new SimpleFormatter();
                fileHandler.setFormatter(formatterTxt);
                applicationLogger.addHandler(fileHandler);
                applicationLogger.setLevel(Configuration.GLOBAL_LOGGER_LEVEL);
                applicationLogger.setUseParentHandlers(false);
                applicationLogger.log(Level.CONFIG, "Logger: {0} creato correttamente.", applicationLogger.getName());
            }
        } catch (IOException e) {
            System.err.println("Errore nella creazione del file di log: " + e.getMessage());
        }
        return applicationLogger;
    }
}