<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Gestione Utenti - Admin</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { background-color: #f8f9fa; }
        .admin-wrapper { max-width: 1200px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .admin-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .admin-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        .styled-table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        .styled-table th, .styled-table td { padding: 16px; text-align: left; border-bottom: 1px solid #eaeaea; }
        .styled-table th { background-color: #f8f9fa; color: #555; font-weight: 600; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; }

        .badge-ruolo { padding: 5px 10px; border-radius: 6px; font-size: 0.85em; font-weight: bold; background: #e9ecef; color: #495057; }
        .badge-admin { background: #cce5ff; color: #004085; }

        .badge-stato { padding: 5px 10px; border-radius: 20px; font-size: 0.85em; font-weight: bold; }
        .stato-attivo { background: #d4edda; color: #155724; }
        .stato-bloccato { background: #f8d7da; color: #721c24; }

        .btn-admin { display: inline-block; padding: 6px 12px; border: none; border-radius: 6px; font-size: 0.85em; font-weight: bold; cursor: pointer; transition: all 0.2s; }
        .btn-green { background: #28a745; color: white; } .btn-green:hover { background: #218838; }
        .btn-red { background: #dc3545; color: white; } .btn-red:hover { background: #c82333; }
        .btn-blue { background: #007bff; color: white; } .btn-blue:hover { background: #0056b3; }
        .btn-gray { background: #6c757d; color: white; } .btn-gray:hover { background: #5a6268; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="admin-wrapper">
    <div class="admin-card">
        <h1>Gestione Utenti Registrati</h1>

        <table class="styled-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Nome e Cognome</th>
                <th>Email</th>
                <th>Ruolo</th>
                <th style="text-align: center;">Ordini</th>
                <th>Stato</th>
                <th>Azioni Rapide</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${listaUtenti}" var="utente">
                <tr>
                    <td style="font-weight: bold; color: #888;">#${utente.id}</td>
                    <td style="font-weight: bold; color: #333;">${utente.nome} ${utente.cognome}</td>
                    <td>${utente.email}</td>
                    <td>
                        <span class="badge-ruolo ${utente.ruolo == 'admin' ? 'badge-admin' : ''}">${utente.ruolo.toUpperCase()}</span>
                    </td>
                    <td style="text-align: center; font-weight: bold;">${conteggioOrdini[utente.id]}</td>
                    <td>
                        <c:if test="${utente.bloccato}"><span class="badge-stato stato-bloccato">Bloccato</span></c:if>
                        <c:if test="${not utente.bloccato}"><span class="badge-stato stato-attivo">Attivo</span></c:if>
                    </td>
                    <td>
                        <c:if test="${utente.id != sessionScope.utenteLoggato.id && utente.id != 1}">
                            <div style="display: flex; gap: 8px;">
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneUtente" method="POST" style="margin: 0;">
                                    <input type="hidden" name="utenteId" value="${utente.id}">
                                    <c:if test="${utente.bloccato}">
                                        <input type="hidden" name="action" value="sblocca">
                                        <button type="submit" class="btn-admin btn-green">Sblocca</button>
                                    </c:if>
                                    <c:if test="${not utente.bloccato}">
                                        <input type="hidden" name="action" value="blocca">
                                        <button type="submit" class="btn-admin btn-red">Blocca</button>
                                    </c:if>
                                </form>

                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneUtente" method="POST" style="margin: 0;">
                                    <input type="hidden" name="utenteId" value="${utente.id}">
                                    <c:if test="${utente.ruolo == 'cliente'}">
                                        <input type="hidden" name="action" value="promuovi">
                                        <button type="submit" class="btn-admin btn-blue">Promuovi Admin</button>
                                    </c:if>
                                    <c:if test="${utente.ruolo == 'admin'}">
                                        <input type="hidden" name="action" value="demuovi">
                                        <button type="submit" class="btn-admin btn-gray">Rimuovi Admin</button>
                                    </c:if>
                                </form>
                            </div>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</main>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>