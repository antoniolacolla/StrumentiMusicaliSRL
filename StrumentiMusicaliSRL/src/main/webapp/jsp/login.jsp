<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Accedi - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <style>
        /* Sfondo leggermente grigio per far risaltare il box bianco */
        body { background-color: #f8f9fa; }

        .login-wrapper { display: flex; justify-content: center; align-items: center; min-height: calc(100vh - 250px); padding: 40px 20px; }

        /* Il Box del Login */
        .login-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.08); width: 100%; max-width: 400px; text-align: center; border: 1px solid #eaeaea; }
        .login-card h2 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 10px; }
        .login-card p { color: #666; margin-bottom: 30px; font-size: 1.05em; }

        /* Campi di testo */
        .form-group { text-align: left; margin-bottom: 20px; }
        .form-group label { display: block; font-weight: 600; color: #444; margin-bottom: 8px; font-size: 0.95em; }
        .form-group input { width: 100%; padding: 12px 15px; border: 1px solid #ccc; border-radius: 8px; font-size: 1em; box-sizing: border-box; transition: border-color 0.3s, box-shadow 0.3s; }
        .form-group input:focus { border-color: #007bff; outline: none; box-shadow: 0 0 0 3px rgba(0,123,255,0.15); }

        /* Pulsante Accedi */
        .btn-login { width: 100%; padding: 14px; background: #007bff; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s, transform 0.1s; margin-top: 10px; }
        .btn-login:hover { background: #0056b3; }
        .btn-login:active { transform: scale(0.98); }

        /* Messaggio di Errore */
        .error-message { background: #f8d7da; color: #721c24; padding: 12px; border-radius: 8px; margin-bottom: 25px; font-size: 0.95em; border: 1px solid #f5c6cb; text-align: left; }

        /* Link Registrazione */
        .login-footer { margin-top: 25px; font-size: 0.95em; color: #666; border-top: 1px solid #eaeaea; padding-top: 20px; }
        .login-footer a { color: #007bff; text-decoration: none; font-weight: bold; }
        .login-footer a:hover { text-decoration: underline; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="login-wrapper">
    <div class="login-card">
        <h2>Bentornato!</h2>
        <p>Accedi per gestire i tuoi ordini e il tuo carrello.</p>

        <c:if test="${not empty errorMessage}">
            <div class="error-message">
                ⚠️ ${errorMessage}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/Dispatcher" method="POST">
            <input type="hidden" name="controllerAction" value="UserManagement.login">

            <div class="form-group">
                <label for="email">Indirizzo Email</label>
                <input type="email" id="email" name="email" placeholder="es. mario.rossi@email.com" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="••••••••" required>
            </div>

            <button type="submit" class="btn-login">Accedi al tuo Account</button>
        </form>

        <div class="login-footer">
            Non hai ancora un account? <br>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewRegistrazione">Registrati ora in 1 minuto</a>
        </div>
    </div>
</main>

<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>