<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E IMPORTAZIONE LIBRERIE
     ==================================================================== --%>
<%-- Imposta il Content-Type e la codifica caratteri UTF-8 per garantire
     il corretto rendering dei caratteri speciali (es. accenti) in tutti i browser. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%-- Importazione delle librerie JSTL (JavaServer Pages Standard Tag Library).
     La libreria 'core' (c) e 'format' (fmt) permettono di inserire logica
     presentazionale senza inquinare la pagina con codice Java (Scriptlet). --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%-- ====================================================================
     2. ELABORAZIONE DINAMICA LATO SERVER (Pattern View Helper)
     ==================================================================== --%>
<%-- jsp:useBean istanzia un oggetto java.util.Date direttamente nella memoria della View. --%>
<jsp:useBean id="date" class="java.util.Date" />

<%-- Il tag fmt:formatDate prende l'oggetto Date, lo formatta estraendo solo
     l'anno a 4 cifre ("yyyy") e inietta il risultato nella variabile 'currentYear'.
     Questo automatizza l'aggiornamento del copyright senza interventi manuali. --%>
<fmt:formatDate value="${date}" pattern="yyyy" var="currentYear" />

<%-- ====================================================================
     3. STRUTTURA SEMANTICA HTML5
     ==================================================================== --%>
<%-- Utilizzo del tag semantico <footer> per definire il ruolo strutturale del blocco. --%>
<footer class="site-footer">
    <div class="footer-inner-container">
        <div class="footer-grid">

            <div class="footer-about">
                <div class="footer-logo">Strumenti<span>Musicali</span></div>
                <p>La tua destinazione per i migliori strumenti musicali. Qualità, passione e competenza al tuo servizio.</p>

                <div class="footer-socials">
                    <%-- ====================================================================
                         4. SICUREZZA FRONT-END E ACCESSIBILITÀ WEB
                         ==================================================================== --%>
                    <%--
                      - target="_blank": Apre il link in una nuova scheda.
                      - rel="noopener noreferrer": Mitigazione di sicurezza contro il Reverse Tabnabbing.
                      - aria-label: Regola WCAG per supportare gli Screen Reader per non vedenti.
                    --%>
                    <a href="https://instagram.com/strumentimusicalisrl" target="_blank" rel="noopener noreferrer" aria-label="Seguici su Instagram">
                        <%-- ${pageContext.request.contextPath} genera dinamicamente la root dell'applicazione.
                             Garantisce che l'immagine venga trovata a prescindere da come Tomcat fa il deploy del progetto. --%>
                        <img src="${pageContext.request.contextPath}/images/icon_instagram.png" alt="Instagram">
                    </a>
                    <a href="https://facebook.com/strumentimusicalisrl" target="_blank" rel="noopener noreferrer" aria-label="Seguici su Facebook">
                        <img src="${pageContext.request.contextPath}/images/icon_facebook.png" alt="Facebook">
                    </a>
                    <a href="https://x.com/strumentisrl" target="_blank" rel="noopener noreferrer" aria-label="Seguici su X (ex Twitter)">
                        <img src="${pageContext.request.contextPath}/images/icon_x.png" alt="X">
                    </a>
                    <a href="https://www.google.com/maps/search/?api=1&query=Via+Giuseppe+Saragat+1+Ferrara" target="_blank" rel="noopener noreferrer" aria-label="Trovaci su Google Maps">
                        <img src="${pageContext.request.contextPath}/images/icon_maps.png" alt="Google Maps">
                    </a>
                </div>
            </div>

            <div class="footer-contact">
                <h4>Contattaci</h4>
                <%-- Tag semantico <address> progettato appositamente per le informazioni di contatto aziendali --%>
                <address>
                    <strong>Sede:</strong><br>
                    StrumentiMusicali S.R.L.<br>
                    c/o Università degli Studi di Ferrara<br>
                    Via Giuseppe Saragat, 1 - 44122 Ferrara
                </address>
                <p>
                    <strong>Email:</strong> <a href="mailto:supporto@strumentimusicali.it">supporto@strumentimusicali.it</a><br>
                    <strong>P. IVA:</strong> IT01234567890
                </p>
            </div>
        </div>

        <div class="footer-bottom">
            <%-- Expression Language (EL) per stampare a video la variabile precedentemente calcolata --%>
            <p>© ${currentYear} StrumentiMusicali S.R.L. - Tutti i diritti riservati.</p>
        </div>
    </div>
</footer>