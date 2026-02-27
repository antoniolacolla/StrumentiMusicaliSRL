// Package del livello DAO
package com.Strumentimusicali.model.dao;

// Importazione delle implementazioni concrete (Le Fabbriche specifiche)
import com.Strumentimusicali.model.dao.CookieImpl.CookieDAOFactory;
import com.Strumentimusicali.model.dao.MySQLJDBCImpl.MySQLJDBCDAOFactory;

import java.util.Map;

/**
 * Superclasse Astratta per l'implementazione del pattern Abstract Factory.
 * Definisce il contratto architetturale globale per l'accesso ai dati.
 * Il Livello Applicativo (Controller) parlerà SOLO con questa classe e con le Interfacce DAO.
 */
public abstract class DAOFactory {

    /* * ====================================================================
     * COSTANTI DI IDENTIFICAZIONE DELLE FABBRICHE
     * Definiscono i "nomi" delle tecnologie di persistenza supportate dal sistema.
     * ==================================================================== */
    public static final String MYSQLJDBCIMPL = "MySQLJDBCImpl";
    public static final String COOKIEIMPL = "CookieImpl";

    /* * ====================================================================
     * CONTRATTO PER LA GESTIONE DELLE TRANSAZIONI
     * Tutte le fabbriche concrete dovranno fornire un'implementazione (anche vuota)
     * per il controllo del ciclo di vita transazionale.
     * ==================================================================== */
    public abstract void beginTransaction();
    public abstract void commitTransaction();
    public abstract void rollbackTransaction();
    public abstract void closeTransaction();

    /* * ====================================================================
     * CONTRATTO PER LA CREAZIONE DEI DAO (Factory Methods)
     * Definisce quali DAO l'infrastruttura è in grado di fornire.
     * Ritorna rigorosamente le Interfacce, MAI le implementazioni concrete.
     * ==================================================================== */
    public abstract UtenteDAO getUtenteDAO();
    public abstract StrumentoDAO getStrumentoDAO();
    public abstract OrdineDAO getOrdineDAO();
    public abstract AdminkeyDAO getAdminkeyDAO();
    public abstract CarrelloDAO getCarrelloDAO();

    /* * ====================================================================
     * IL MOTORE DELL'ABSTRACT FACTORY
     * ==================================================================== */
    /**
     * Metodo Factory Statico.
     * Agisce da "Selettore": riceve in input una stringa (letta tipicamente dal Configuration.java)
     * e restituisce l'istanza della Fabbrica Concreta appropriata.
     */
    public static DAOFactory getDAOFactory(String whichFactory, Map factoryParameters) {

        // Selettore basato su costanti
        if (whichFactory.equals(MYSQLJDBCIMPL)) {
            // Istanzia e restituisce la Fabbrica che produce DAO per MySQL
            return new MySQLJDBCDAOFactory(factoryParameters);

        } else if (whichFactory.equals(COOKIEIMPL)) {
            // Istanzia e restituisce la Fabbrica che produce DAO per i Cookie
            return new CookieDAOFactory(factoryParameters);

        } else {
            // Fail-safe nel caso venga richiesta una tecnologia non implementata
            return null;
        }
    }
}