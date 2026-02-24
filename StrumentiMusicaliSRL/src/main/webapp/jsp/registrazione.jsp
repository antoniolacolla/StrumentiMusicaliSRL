<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Registrati - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body { background-color: #f8f9fa; }

        .reg-wrapper { display: flex; justify-content: center; align-items: center; min-height: calc(100vh - 200px); padding: 50px 20px; }

        /* Box Registrazione */
        .reg-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.08); width: 100%; max-width: 500px; border: 1px solid #eaeaea; }
        .reg-card h2 { margin-top: 0; color: #333; font-size: 2em; text-align: center; margin-bottom: 10px; }
        .reg-card p { color: #666; text-align: center; margin-bottom: 30px; font-size: 1.05em; }

        /* Griglia per Nome e Cognome affiancati */
        .form-row { display: flex; gap: 15px; margin-bottom: 20px; }
        .form-row .form-group { flex: 1; margin-bottom: 0; }

        .form-group { text-align: left; margin-bottom: 20px; }
        .form-group label { display: block; font-weight: 600; color: #444; margin-bottom: 8px; font-size: 0.95em; }
        .form-group input { width: 100%; padding: 12px 15px; border: 1px solid #ccc; border-radius: 8px; font-size: 1em; box-sizing: border-box; transition: all 0.3s; }
        .form-group input:focus { border-color: #28a745; outline: none; box-shadow: 0 0 0 3px rgba(40,167,69,0.15); }

        /* Pulsante Registrati (Verde come il successo) */
        .btn-reg { width: 100%; padding: 14px; background: #28a745; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s; margin-top: 10px; }
        .btn-reg:hover { background: #218838; }

        /* Messaggi */
        .error-message { background: #f8d7da; color: #721c24; padding: 12px; border-radius: 8px; margin-bottom: 25px; border: 1px solid #f5c6cb; font-size: 0.95em; }

        .reg-footer { margin-top: 25px; text-align: center; font-size: 0.95em; color: #666; border-top: 1px solid #eaeaea; padding-top: 20px; }
        .reg-footer a { color: #007bff; text-decoration: none; font-weight: bold; }
        .reg-footer a:hover { text-decoration: underline; }

        /* Responsive per cellulari */
        @media (max-width: 480px) {
            .form-row { flex-direction: column; gap: 20px; }
        }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="reg-wrapper">
    <div class="reg-card">
        <h2>Crea Account</h2>
        <p>Unisciti alla nostra community di musicisti!</p>

        <c:if test="${not empty errorMessage}">
            <div class="error-message">
                ⚠️ ${errorMessage}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/Dispatcher" method="POST">
            <input type="hidden" name="controllerAction" value="UserManagement.register">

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
                <input type="email" id="email" name="email" placeholder="mario.rossi@esempio.com" required>
            </div>

            <div class="form-group">
                <label for="password">Crea Password</label>
                <input type="password" id="password" name="password" placeholder="Minimo 8 caratteri" required>
            </div>

            <input type="hidden" name="ruolo" value="cliente">

            <button type="submit" class="btn-reg">Completa Registrazione</button>
        </form>

        <div class="reg-footer">
            Hai già un account? <br>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewLogin">Torna al Login</a>
        </div>
    </div>
</main>

<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>