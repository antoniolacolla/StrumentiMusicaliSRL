package com.Strumentimusicali.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.Strumentimusicali.model.dao.DAOFactory;
import com.Strumentimusicali.model.dao.StrumentoDAO;
import com.Strumentimusicali.services.config.Configuration;
import com.Strumentimusicali.services.logservice.LogService;
import java.util.logging.Level;

public class HomeManagement {

    public static void view(HttpServletRequest request, HttpServletResponse response) {
        DAOFactory daoFactory = null;
        try {
            // 1. Apriamo la connessione al database tramite la Factory
            daoFactory = DAOFactory.getDAOFactory(Configuration.DAO_IMPL, null);
            daoFactory.beginTransaction();

            // 2. Prendiamo il DAO degli strumenti
            StrumentoDAO strumentoDAO = daoFactory.getStrumentoDAO();

            // 3. Recuperiamo i prodotti in vetrina
            request.setAttribute("vetrina", strumentoDAO.findInVetrina());

            // 4. Chiudiamo la transazione con successo
            daoFactory.commitTransaction();

            // 5. Diciamo al Dispatcher quale pagina JSP mostrare
            // Questo cercherà il file in /jsp/index.jsp
            request.setAttribute("viewUrl", "index");

        } catch (Exception e) {
            if (daoFactory != null) daoFactory.rollbackTransaction();
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nella Home", e);
        } finally {
            if (daoFactory != null) daoFactory.closeTransaction();
        }
    }
}