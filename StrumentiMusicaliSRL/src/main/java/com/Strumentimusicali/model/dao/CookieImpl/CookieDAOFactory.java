package com.Strumentimusicali.model.dao.CookieImpl;

import com.Strumentimusicali.model.dao.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

public class CookieDAOFactory extends DAOFactory {

    private Map factoryParameters;
    private HttpServletRequest request;
    private HttpServletResponse response;

    public CookieDAOFactory(Map factoryParameters) {
        this.factoryParameters = factoryParameters;
    }

    @Override
    public void beginTransaction() {
        try {
            this.request = (HttpServletRequest) factoryParameters.get("request");
            this.response = (HttpServletResponse) factoryParameters.get("response");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override public void commitTransaction() {}
    @Override public void rollbackTransaction() {}
    @Override public void closeTransaction() {}

    @Override
    public UtenteDAO getUtenteDAO() { return new UtenteDAOCookieImpl(request, response); }

    @Override
    public CarrelloDAO getCarrelloDAO() { return new CarrelloDAOCookieImpl(request, response); }

    // I Cookie non sanno gestire prodotti, ordini o chiavi admin (solo il database lo fa)
    @Override public StrumentoDAO getStrumentoDAO() { throw new UnsupportedOperationException("Non supportato"); }
    @Override public OrdineDAO getOrdineDAO() { throw new UnsupportedOperationException("Non supportato"); }
    @Override public AdminkeyDAO getAdminkeyDAO() { throw new UnsupportedOperationException("Non supportato"); }
}