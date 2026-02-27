<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Accedi - Strumenti Musicali</title>

    <%-- Resource Hints per Web Fonts --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS E DESIGN DELL'AUTENTICAZIONE
         ==================================================================== --%>
    <style>
        /* Layout Strutturale: Centratura assoluta (Vertical & Horizontal Centering)
           Usa Flexbox per posizionare la card di login esattamente al centro dello schermo,
           calcolando l'altezza dinamica (100vh - ingombro di header e footer). */
        .login-wrapper { display: flex; justify-content: center; align-items: center; min-height: calc(100vh - 250px); padding: 40px 20px; }

        /* UI Pattern: Authentication Card
           Un contenitore stretto (max-width: 400px) favorisce il focus cognitivo dell'utente
           sui campi sensibili da compilare. */
        .login-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.08); width: 100%; max-width: 400px; text-align: center; border: 1px solid #eaeaea; }
        .login-card h2 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 10px; }
        .login-card p { color: #666; margin-bottom: 30px; }

        /* Componente UI: Error Banner (Feedback Visivo Negativo) */
        .error-message { background: #f8d7da; color: #721c24; padding: 10px; border-radius: 6px; margin-bottom: 20px; font-weight: bold; border: 1px solid #f5c6cb; }

        /* Stili dei form con focus sull'Accessibilità (WCAG) */
        .form-group { margin-bottom: 20px; text-align: left; }
        .form-group label { display: block; font-weight: 600; color: #444; margin-bottom: 8px; font-size: 0.95em; }
        .form-group input { width: 100%; padding: 12px 15px; border: 1px solid #ccc; border-radius: 8px; font-size: 1em; box-sizing: border-box; transition: all 0.3s; }

        /* Micro-interazione vitale: l'outline personalizzato sul :focus aiuta
           la navigazione tramite tastiera (Tab key) per gli utenti con disabilità motorie. */
        .form-group input:focus { border-color: #007bff; outline: none; box-shadow: 0 0 0 3px rgba(0,123,255,0.15); }

        /* Call-to-Action Primaria */
        .btn-login { width: 100%; padding: 14px; background-color: #007bff; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s; margin-top: 10px; }
        .btn-login:hover { background-color: #0056b3; }

        /* Link di Onboarding (Fallback) */
        .login-footer { margin-top: 25px; font-size: 0.95em; color: #666; border-top: 1px solid #eaeaea; padding-top: 20px; }
        .login-footer a { color: #007bff; font-weight: bold; }
        .login-footer a:hover { text-decoration: underline; }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="login-wrapper">
    <div class="login-card">
        <h2>Bentornato!</h2>
        <p>Accedi per gestire i tuoi ordini e il tuo carrello.</p>

        <%-- ====================================================================
             3. GESTIONE DEGLI ERRORI (Feedback Loop)
             ==================================================================== --%>
        <%-- Se il Controller (UserManagement) intercetta credenziali errate o
             un utente bloccato, inietta la stringa "errorMessage" nella Request.
             La JSP la intercetta e mostra dinamicamente il banner rosso di errore. --%>
        <c:if test="${not empty errorMessage}">
            <div class="error-message">⚠️ ${errorMessage}</div>
        </c:if>

        <%-- ====================================================================
             4. SICUREZZA E TRASMISSIONE DATI SENSIBILI
             ==================================================================== --%>
        <%-- REGOLA D'ORO DELLA SICUREZZA: Mai usare method="GET" per i form di login. --%>
        <form action="${pageContext.request.contextPath}/Dispatcher" method="POST">

            <%-- Pattern Front Controller: Indirizzamento dell'azione --%>
            <input type="hidden" name="controllerAction" value="UserManagement.login">

            <div class="form-group">
                <label for="email">Indirizzo Email</label>
                <%-- Validazione Client-Side HTML5: type="email" forza il controllo della chiocciola (@),
                     'required' impedisce il submit di campi vuoti, alleggerendo il carico sul server. --%>
                <input type="email" id="email" name="email" placeholder="es. mario.rossi@email.com" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <%-- Sicurezza Visiva: type="password" oscura (masking) i caratteri digitati a schermo --%>
                <input type="password" id="password" name="password" placeholder="••••••••" required>
            </div>

            <button type="submit" class="btn-login">Accedi al tuo Account</button>
        </form>

        <div class="login-footer">
            Non hai ancora un account? <br>
            <%-- Routing per l'acquisizione di nuovi utenti (User Acquisition) --%>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewRegistrazione">Registrati ora in 1 minuto</a>
        </div>
    </div>
</main>

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>