package com.Strumentimusicali.dispatcher;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.logging.Level;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.Strumentimusicali.services.logservice.LogService;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024, // 1 MB
        maxFileSize = 1024 * 1024 * 10, // 10 MB
        maxRequestSize = 1024 * 1024 * 50 // 50 MB
)
@WebServlet(name = "Dispatcher", urlPatterns = {"/Dispatcher", ""})
public class Dispatcher extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String controllerAction = request.getParameter("controllerAction");

            if (controllerAction == null) {
                controllerAction = "HomeManagement.view";
            }

            String[] splittedAction = controllerAction.split("\\.");

            // CORREZIONE APPLICATA QUI: "Controller" con la C maiuscola
            Class<?> controllerClass = Class.forName("com.Strumentimusicali.Controller." + splittedAction[0]);
            Method controllerMethod = controllerClass.getMethod(splittedAction[1], HttpServletRequest.class, HttpServletResponse.class);

            controllerMethod.invoke(null, request, response);

            String viewUrl = (String) request.getAttribute("viewUrl");
            if (viewUrl != null) {
                // IL DISPATCHER CERCA I FILE NELLA CARTELLA "jsp/"
                RequestDispatcher rd = request.getRequestDispatcher("jsp/" + viewUrl + ".jsp");
                rd.forward(request, response);
            }

        } catch (Exception e) {
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore nel Dispatcher Servlet", e);
            e.printStackTrace(out);
            throw new ServletException("Dispatcher Servlet Error", e);
        } finally {
            out.close();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Dispatcher per Strumenti Musicali";
    }
}