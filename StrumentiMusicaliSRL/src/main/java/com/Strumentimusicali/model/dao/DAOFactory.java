package com.Strumentimusicali.model.dao;

import com.Strumentimusicali.model.dao.CookieImpl.CookieDAOFactory;
import com.Strumentimusicali.model.dao.MySQLJDBCImpl.MySQLJDBCDAOFactory;
import java.util.Map;

public abstract class DAOFactory {
    public static final String MYSQLJDBCIMPL = "MySQLJDBCImpl";
    public static final String COOKIEIMPL= "CookieImpl";

    public abstract void beginTransaction();
    public abstract void commitTransaction();
    public abstract void rollbackTransaction();
    public abstract void closeTransaction();

    public abstract UtenteDAO getUtenteDAO();
    public abstract StrumentoDAO getStrumentoDAO();
    public abstract OrdineDAO getOrdineDAO();
    public abstract AdminkeyDAO getAdminkeyDAO();
    public abstract CarrelloDAO getCarrelloDAO();

    public static DAOFactory getDAOFactory(String whichFactory, Map factoryParameters) {
        if (whichFactory.equals(MYSQLJDBCIMPL)) {
            return new MySQLJDBCDAOFactory(factoryParameters);
        } else if (whichFactory.equals(COOKIEIMPL)) {
            return new CookieDAOFactory(factoryParameters);
        } else {
            return null;
        }
    }
}