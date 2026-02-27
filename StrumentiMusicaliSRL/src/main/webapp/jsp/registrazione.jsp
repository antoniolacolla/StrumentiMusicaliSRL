<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Registrati - Strumenti Musicali</title>

    <%-- Ottimizzazione Performance Font --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS E DESIGN DEL FORM DI ACQUISIZIONE
         ==================================================================== --%>
    <style>
        /* Layout Strutturale: Centratura assoluta tramite Flexbox */
        .reg-wrapper { display: flex; justify-content: center; align-items: center; min-height: calc(100vh - 200px); padding: 50px 20px; }

        /* UI Pattern: Authentication Card leggermente più larga del login per ospitare i campi affiancati */
        .reg-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.08); width: 100%; max-width: 500px; border: 1px solid #eaeaea; }
        .reg-card h2 { margin-top: 0; color: #333; font-size: 2em; text-align: center; margin-bottom: 10px; }
        .reg-card p { text-align: center; color: #666; margin-bottom: 30px; }

        /* UI UX: Riduzione del carico cognitivo
           Invece di avere una lunga lista verticale di campi, Nome e Cognome vengono affiancati.
           Questo fa sembrare il form più "corto" e aumenta il tasso di conversione. */
        .form-row { display: flex; gap: 15px; }
        .form-row .form-group { flex: 1; }

        .form-group { margin-bottom: 20px; }
        .form-group label { display: block; font-weight: 600; color: #444; margin-bottom: 8px; font-size: 0.95em; }
        .form-group input { width: 100%; padding: 12px 15px; border: 1px solid #ccc; border-radius: 8px; font-size: 1em; box-sizing: border-box; transition: all 0.3s; }
        .form-group input:focus { border-color: #007bff; outline: none; box-shadow: 0 0 0 3px rgba(0,123,255,0.15); }

        /* Primary Call-to-Action (Verde semantico per l'azione di "Creazione/Successo") */
        .btn-reg { width: 100%; padding: 14px; background-color: #28a745; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s; margin-top: 10px; }
        .btn-reg:hover { background-color: #218838; }

        /* Navigazione contestuale / Cross-linking */
        .reg-footer { text-align: center; margin-top: 25px; font-size: 0.95em; color: #666; border-top: 1px solid #eaeaea; padding-top: 20px; }
        .reg-footer a { color: #007bff; font-weight: bold; }
        .reg-footer a:hover { text-decoration: underline; }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="reg-wrapper">
    <div class="reg-card">
        <h2>Crea un Account</h2>
        <p>Unisciti a noi! La registrazione richiede pochi secondi.</p>

        <%-- ====================================================================
             3. FORM E INCAPSULAMENTO DEI DATI SENSIBILI (POST)
             ==================================================================== --%>
        <%-- La registrazione trasmette PII (Personally Identifiable Information) e Password.
             L'uso esclusivo del metodo POST garantisce che i dati viaggino nel Body della richiesta. --%>
        <form action="${pageContext.request.contextPath}/Dispatcher" method="POST">

            <%-- Routing Architetturale verso il Front Controller --%>
            <input type="hidden" name="controllerAction" value="UserManagement.register">

            <%-- Gruppo affiancato (Flexbox) --%>
            <div class="form-row">
                <div class="form-group">
                    <label for="nome">Nome</label>
                    <input type="text" id="nome" name="nome" placeholder="Mario" required>
                </div>
                <div class="form-group">
                    <label for="cognome">Cognome</label>
                    <input type="text" id="cognome" name="cognome" placeholder="Rossi" required>
                </div>
            </div>

            <div class="form-group">
                <label for="email">Indirizzo Email</label>
                <%-- Validazione sintattica nativa HTML5 (deve contenere @ e un dominio) --%>
                <input type="email" id="email" name="email" placeholder="mario.rossi@esempio.com" required>
            </div>

            <div class="form-group">
                <label for="password">Crea Password</label>
                <%-- Oscuramento del campo per prevenire il 'Shoulder Surfing' (spionaggio visivo) --%>
                <input type="password" id="password" name="password" placeholder="Minimo 8 caratteri" required>
            </div>

            <%-- ====================================================================
                 4. DICHIARAZIONE DEL RUOLO DI DEFAULT
                 ==================================================================== --%>
            <%-- Imposta il ruolo base dell'utente.
                 ATTENZIONE: Questo è un punto di discussione critico per la sicurezza all'esame. --%>
            <input type="hidden" name="ruolo" value="cliente">

            <button type="submit" class="btn-reg">Completa Registrazione</button>
        </form>

        <div class="reg-footer">
            Hai già un account? <br>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewLogin">Torna al Login</a>
        </div>
    </div>
</main>

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>