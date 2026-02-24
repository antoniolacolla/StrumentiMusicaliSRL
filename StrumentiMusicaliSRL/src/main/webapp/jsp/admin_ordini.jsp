<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Gestione Ordini - Admin</title>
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
        .styled-table th, .styled-table td { padding: 16px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; font-weight: 600; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; }

        .order-id { font-weight: bold; color: #007bff; font-size: 1.1em; }
        .order-total { font-weight: bold; color: #28a745; font-size: 1.1em; }

        /* Select Formattato */
        .status-select { padding: 8px 12px; border: 1px solid #ccc; border-radius: 6px; font-size: 0.95em; font-family: inherit; font-weight: bold; color: #444; background-color: #fff; cursor: pointer; outline: none; transition: border-color 0.2s; }
        .status-select:focus { border-color: #007bff; }

        .btn-save-status { background: #28a745; color: white; border: none; padding: 9px 15px; border-radius: 6px; font-weight: bold; cursor: pointer; transition: background 0.2s; margin-left: 5px; }
        .btn-save-status:hover { background: #218838; }

        .empty-orders { text-align: center; padding: 50px; color: #666; font-size: 1.2em; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="admin-wrapper">
    <div class="admin-card">
        <h1>Gestione Ordini Clienti</h1>

        <c:choose>
            <c:when test="${empty listaOrdini}">
                <div class="empty-orders">Nessun ordine presente nel sistema in questo momento.</div>
            </c:when>
            <c:otherwise>
                <table class="styled-table">
                    <thead>
                    <tr>
                        <th>ID Ordine</th>
                        <th>Data</th>
                        <th>Cliente (ID)</th>
                        <th>Totale</th>
                        <th style="text-align: right;">Aggiorna Stato</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${listaOrdini}" var="ordine">
                        <tr>
                            <td class="order-id">#${ordine.id}</td>
                            <td>${ordine.data}</td>
                            <td>Utente #${ordine.idUtente}</td>
                            <td class="order-total">${ordine.totale} €</td>
                            <td style="text-align: right;">
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneOrdine" method="POST" style="margin: 0; display: inline-flex; align-items: center;">
                                    <input type="hidden" name="idOrdine" value="${ordine.id}">

                                    <select name="nuovoStato" class="status-select">
                                        <option value="In elaborazione" ${ordine.stato == 'In elaborazione' ? 'selected' : ''}>⏳ In elaborazione</option>
                                        <option value="Spedito" ${ordine.stato == 'Spedito' ? 'selected' : ''}>🚚 Spedito</option>
                                        <option value="Consegnato" ${ordine.stato == 'Consegnato' ? 'selected' : ''}>✅ Consegnato</option>
                                        <option value="Annullato" ${ordine.stato == 'Annullato' ? 'selected' : ''}>❌ Annullato</option>
                                    </select>

                                    <button type="submit" class="btn-save-status">Salva</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>