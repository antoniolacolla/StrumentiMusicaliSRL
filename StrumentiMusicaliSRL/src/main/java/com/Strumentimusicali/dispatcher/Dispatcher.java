// Definizione del package in cui risiede la Servlet
package com.Strumentimusicali.dispatcher;

// Importazione delle librerie standard di Java per input/output e reflection
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.logging.Level;

// Importazione delle librerie Jakarta Servlet per la gestione delle richieste web
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Importazione del servizio di logging personalizzato del progetto
import com.Strumentimusicali.services.logservice.LogService;

/**
 * La classe Dispatcher implementa il pattern Front Controller.
 * Estende HttpServlet per poter gestire le richieste HTTP del server Tomcat.
 */

/* * L'annotazione @MultipartConfig è fondamentale per permettere alla Servlet di ricevere
 * file (immagini dei prodotti) tramite form 'multipart/form-data'.
 */
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024, // Se il file supera 1 MB, viene scritto su disco anziché restare in RAM
        maxFileSize = 1024 * 1024 * 10,  // Dimensione massima consentita per un singolo file: 10 MB
        maxRequestSize = 1024 * 1024 * 50 // Dimensione massima totale della richiesta (file + dati): 50 MB
)

/* * @WebServlet definisce gli URL di accesso. Risponde sia alla chiamata esplicita "/Dispatcher"
 * sia alla radice del sito "", agendo quindi come home page predefinita.
 */
@WebServlet(name = "Dispatcher", urlPatterns = {"/Dispatcher", ""})
public class Dispatcher extends HttpServlet {

    /**
     * Metodo unico per processare sia richieste GET che POST.
     * Centralizza la logica di routing per evitare ridondanza.
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Imposta il tipo di contenuto della risposta come HTML e la codifica caratteri UTF-8
        response.setContentType("text/html;charset=UTF-8");

        // Ottiene lo stream di output per scrivere l'eventuale risposta o messaggi di errore
        PrintWriter out = response.getWriter();

        try {
            /* * 1. RECUPERO DELL'AZIONE
             * Legge il parametro "controllerAction" inviato dal client (es: "UserManagement.login")
             */
            String controllerAction = request.getParameter("controllerAction");

            /* * Se non viene specificata alcuna azione (es: accesso alla home),
             * il sistema imposta di default la visualizzazione della vetrina.
             */
            if (controllerAction == null) {
                controllerAction = "HomeManagement.view";
            }

            /* * 2. PARSING DELLA STRINGA
             * Divide la stringa usando il punto come separatore.
             * splittedAction[0] sarà il nome della classe (es: UserManagement)
             * splittedAction[1] sarà il nome del metodo (es: login)
             */
            String[] splittedAction = controllerAction.split("\\.");

            /* * 3. CARICAMENTO DINAMICO (REFLECTION)
             * Carica la classe Controller corrispondente basandosi sulla stringa ricevuta.
             */
            Class<?> controllerClass = Class.forName("com.Strumentimusicali.Controller." + splittedAction[0]);

            /* * 4. RICERCA DEL METODO
             * Cerca nella classe il metodo specifico che accetta come parametri HttpServletRequest e HttpServletResponse.
             */
            Method controllerMethod = controllerClass.getMethod(splittedAction[1], HttpServletRequest.class, HttpServletResponse.class);

            /* * 5. INVOCAZIONE DEL METODO
             * Esegue il metodo trovato. Il primo parametro è 'null' poiché i metodi nei Controller sono statici.
             */
            controllerMethod.invoke(null, request, response);

            /* * 6. GESTIONE DELLA VISTA (VIEW)
             * Recupera l'attributo "viewUrl" che il Controller ha impostato durante la sua esecuzione.
             */
            String viewUrl = (String) request.getAttribute("viewUrl");

            if (viewUrl != null) {
                /* * Se il controller ha indicato una vista, il Dispatcher inoltra (forward) la richiesta
                 * alla cartella delle JSP. L'utente non vede il percorso reale dei file .jsp.
                 */
                RequestDispatcher rd = request.getRequestDispatcher("jsp/" + viewUrl + ".jsp");
                rd.forward(request, response);
            }

        } catch (Exception e) {
            /* * GESTIONE DELLE ECCEZIONI
             * In caso di errore (es: classe o metodo non trovati), l'errore viene loggato nel file di log del server.
             */
            LogService.getApplicationLogger().log(Level.SEVERE, "Errore fatale nel Dispatcher Servlet", e);

            // Stampa lo stack trace sulla pagina per facilitare il debug durante lo sviluppo
            e.printStackTrace(out);

            // Rilancia l'eccezione come ServletException per informare il container (Tomcat)
            throw new ServletException("Dispatcher Servlet Error", e);
        } finally {
            // Chiude il flusso di output in ogni caso
            out.close();
        }
    }

    /* * Implementazione del metodo doGet richiesto dalle Servlet.
     * Invia la richiesta a processRequest.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /* * Implementazione del metodo doPost richiesto dalle Servlet.
     * Invia la richiesta a processRequest.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /* Restituisce una breve descrizione della Servlet */
    @Override
    public String getServletInfo() {
        return "Dispatcher per E-Commerce Strumenti Musicali";
    }
}