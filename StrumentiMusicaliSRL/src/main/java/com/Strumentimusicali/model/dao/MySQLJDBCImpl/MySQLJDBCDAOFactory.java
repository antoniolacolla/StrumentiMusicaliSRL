package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import com.Strumentimusicali.model.dao.*;
import com.Strumentimusicali.model.dao.ConnectionManager;

public class MySQLJDBCDAOFactory extends DAOFactory {

    private Map factoryParameters;
    private Connection connection;

    public MySQLJDBCDAOFactory(Map factoryParameters) {
        this.factoryParameters = factoryParameters;
    }

    @Override
    public void beginTransaction() {
        try {
            this.connection = ConnectionManager.getConnection();
            this.connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void commitTransaction() {
        try {
            this.connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void rollbackTransaction() {
        try {
            this.connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void closeTransaction() {
        try {
            this.connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public UtenteDAO getUtenteDAO() {
        return new UtenteDAOMySQLJDBCImpl(connection);
    }

    @Override
    public StrumentoDAO getStrumentoDAO() {
        return new StrumentoDAOMySQLJDBCImpl(connection);
    }

    @Override
    public OrdineDAO getOrdineDAO() {
        return new OrdineDAOMySQLJDBCImpl(connection);
    }

    @Override
    public AdminkeyDAO getAdminkeyDAO() {
        return new AdminkeyDAOMySQLJDBCImpl(connection);
    }

    @Override
    public CarrelloDAO getCarrelloDAO() {
        throw new UnsupportedOperationException("Non supportato");
    }
}