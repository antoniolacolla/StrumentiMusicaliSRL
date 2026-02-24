<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Storico Ordini - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { background-color: #f8f9fa; }
        .orders-wrapper { max-width: 1000px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .orders-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .orders-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        /* Stile Tabella Elegante */
        .styled-table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        .styled-table th, .styled-table td { padding: 16px; text-align: left; border-bottom: 1px solid #eaeaea; }
        .styled-table th { background-color: #f8f9fa; color: #555; font-weight: 600; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; }
        .styled-table td { color: #444; vertical-align: middle; }

        .order-id { font-weight: bold; color: #007bff; }
        .order-total { font-weight: bold; font-size: 1.1em; color: #28a745; }

        /* Badge Stato Ordine */
        .status-badge { padding: 6px 12px; border-radius: 20px; font-size: 0.85em; font-weight: bold; display: inline-block; }
        .status-completato { background: #d4edda; color: #155724; }
        .status-spedito { background: #cce5ff; color: #004085; }
        .status-in-elaborazione { background: #fff3cd; color: #856404; }
        .status-annullato { background: #f8d7da; color: #721c24; }

        /* Bottoni */
        .btn-action { display: inline-block; padding: 8px 16px; background: #007bff; color: white; border: none; border-radius: 6px; font-size: 0.9em; font-weight: bold; cursor: pointer; text-decoration: none; transition: background 0.3s; }
        .btn-action:hover { background: #0056b3; }

        .empty-state { text-align: center; padding: 60px 20px; }
        .empty-state h3 { color: #666; margin-bottom: 15px; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="orders-wrapper">
    <div class="orders-card">
        <h1>Il Tuo Storico Ordini</h1>

        <c:choose>
            <c:when test="${empty listaOrdini}">
                <div class="empty-state">
                    <h3>Non hai ancora effettuato nessun ordine.</h3>
                    <p>Esplora il nostro catalogo e trova lo strumento perfetto per te!</p>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-action" style="margin-top: 20px; padding: 12px 24px; font-size: 1.1em;">Inizia gli Acquisti</a>
                </div>
            </c:when>
            <c:otherwise>
                <table class="styled-table">
                    <thead>
                    <tr>
                        <th>ID Ordine</th>
                        <th>Data</th>
                        <th>Totale</th>
                        <th>Stato</th>
                        <th style="text-align: right;">Azioni</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${listaOrdini}" var="ordine">
                        <tr>
                            <td class="order-id">#${ordine.id}</td>
                            <td>${ordine.data}</td>
                            <td class="order-total">${ordine.totale} €</td>
                            <td>
                                <span class="status-badge status-${ordine.stato.toLowerCase().replace(' ', '-')}">${ordine.stato}</span>
                            </td>
                            <td style="text-align: right;">
                                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.viewDettaglioOrdine&id=${ordine.id}" class="btn-action">Vedi Dettagli</a>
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