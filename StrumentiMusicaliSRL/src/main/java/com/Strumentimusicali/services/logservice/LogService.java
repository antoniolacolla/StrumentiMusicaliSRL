// Package relativo ai servizi infrastrutturali trasversali
package com.Strumentimusicali.services.logservice;

// Importazioni per la gestione degli stream di input/output
import java.io.IOException;

// Importazioni della libreria nativa Java per il logging (JUL - Java Util Logging)
import java.util.logging.*;

// Importazione della configurazione globale di sistema
import com.Strumentimusicali.services.config.Configuration;

/**
 * Servizio infrastrutturale per la gestione centralizzata dei Log di sistema.
 * Implementa una variante del Pattern Singleton per garantire che in tutta l'applicazione
 * esista un solo ed unico flusso di scrittura verso il file di log (evitando lock sul file system).
 */
public class LogService {

    /* * ====================================================================
     * RISORSA STATICA CONDIVISA (Il Singleton)
     * ==================================================================== */
    // Variabile di classe (static) che manterrà l'unica istanza del Logger in RAM
    private static Logger applicationLogger;

    /**
     * Costruttore privato.
     * Questa è la firma inconfondibile del Pattern Singleton.
     * Impedisce a qualsiasi altra classe (es. i Controller) di fare un "new LogService()".
     */
    private LogService() {
    }

    /* * ====================================================================
     * FACTORY METHOD / SINGLETON ACCESS POINT (Lazy Initialization)
     * ==================================================================== */
    /**
     * Metodo statico globale che restituisce l'istanza unica del Logger.
     * Implementa la "Lazy Initialization" (Inizializzazione Pigra): l'oggetto viene
     * creato fisicamente in memoria solo la prima volta che qualcuno lo richiede.
     */
    public static Logger getApplicationLogger() {

        // Oggetti per formattare il testo e per scrivere fisicamente sul file
        SimpleFormatter formatterTxt;
        Handler fileHandler;

        try {
            /* * CONTROLLO DI ESISTENZA (The Singleton Check)
             * Se applicationLogger è null, significa che è la prima volta che viene chiamato.
             * Altrimenti, salta l'if e restituisce direttamente l'istanza già esistente.
             */
            if (applicationLogger == null) {

                // 1. Inizializza il logger assegnandogli un namespace globale prelevato dalla Configurazione
                applicationLogger = Logger.getLogger(Configuration.GLOBAL_LOGGER_NAME);

                /* * 2. CONFIGURAZIONE DEL CANALE DI OUTPUT (FileHandler)
                 * Imposta il file fisico sul server dove salvare i log.
                 * Il parametro 'true' è vitale: abilita la modalità "Append".
                 * Senza questo, ad ogni riavvio del server Tomcat, il file verrebbe sovrascritto,
                 * perdendo tutto lo storico degli errori (Audit Trail).
                 */
                fileHandler = new FileHandler(Configuration.GLOBAL_LOGGER_FILE, true);

                // 3. Formattazione: usa un formato testuale semplice e leggibile (data, ora, livello, messaggio)
                formatterTxt = new SimpleFormatter();
                fileHandler.setFormatter(formatterTxt);

                // 4. Collega il gestore del file al Logger principale
                applicationLogger.addHandler(fileHandler);

                // 5. Imposta la granularità del log (es. registra solo da SEVERE in su, oppure anche INFO e DEBUG)
                applicationLogger.setLevel(Configuration.GLOBAL_LOGGER_LEVEL);

                /* * 6. OTTIMIZZAZIONE DELLA CONSOLE
                 * Disabilita l'ereditarietà degli handler genitore (solitamente la Console del server).
                 * Questo evita che Tomcat stampi l'errore sia nel nostro file .log personalizzato,
                 * sia nel file catalina.out di default, raddoppiando inutilmente l'uso del disco.
                 */
                applicationLogger.setUseParentHandlers(false);

                // Scrive un messaggio di test per confermare la corretta inizializzazione
                applicationLogger.log(Level.CONFIG, "Logger attivato correttamente.");
            }
        } catch (IOException e) {
            /* * GRACEFUL DEGRADATION (Degradazione Graziosa)
             * Cosa succede se il server ha il disco fisso pieno o mancano i permessi di scrittura?
             * La creazione del FileHandler lancia un'IOException.
             * Invece di far esplodere l'intera applicazione e-commerce, catturiamo l'errore
             * e facciamo un "Fallback" stampando l'anomalia sullo standard error di sistema.
             */
            System.err.println("Errore impossibile creare il file di Log: " + e.getMessage());
        }

        // Restituisce l'istanza (appena creata o già esistente dalla RAM)
        return applicationLogger;
    }
}