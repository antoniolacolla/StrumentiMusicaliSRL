<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Dettaglio Ordine #${ordine.id} - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { background-color: #f8f9fa; }
        .detail-wrapper { max-width: 1000px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .detail-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        .header-flex { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; margin-bottom: 30px; }
        .header-flex h1 { margin: 0; color: #333; font-size: 2em; }

        /* Griglia Informazioni Ordine */
        .info-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; background-color: #f8fbff; border: 1px solid #b8daff; padding: 25px; border-radius: 8px; margin-bottom: 35px; }
        .info-box h3 { margin: 0 0 8px 0; color: #0056b3; font-size: 0.9em; text-transform: uppercase; letter-spacing: 1px; }
        .info-box p { margin: 0; color: #333; font-weight: 600; font-size: 1.1em; line-height: 1.4; }

        /* Tabella Prodotti */
        .products-title { color: #444; margin-bottom: 15px; font-size: 1.4em; }
        .styled-table { width: 100%; border-collapse: collapse; }
        .styled-table th, .styled-table td { padding: 16px; text-align: left; border-bottom: 1px solid #eaeaea; }
        .styled-table th { background-color: #f8f9fa; color: #555; font-weight: 600; }
        .styled-table td { color: #444; vertical-align: middle; }
        .product-name { font-weight: bold; color: #333; }

        /* Totale Footer */
        .total-footer { background-color: #f8f9fa; text-align: right; padding: 20px; border-radius: 8px; margin-top: 20px; border: 1px solid #eaeaea; font-size: 1.3em; color: #333; }
        .total-footer strong { color: #28a745; font-size: 1.4em; margin-left: 15px; }

        /* Bottoni */
        .btn-outline { display: inline-block; padding: 12px 24px; background: transparent; color: #6c757d; border: 2px solid #ced4da; border-radius: 8px; font-weight: bold; text-decoration: none; transition: all 0.3s; margin-top: 30px; }
        .btn-outline:hover { background: #e9ecef; color: #495057; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="detail-wrapper">
    <div class="detail-card">

        <div class="header-flex">
            <h1>Dettaglio Ordine #${ordine.id}</h1>
        </div>

        <div class="info-grid">
            <div class="info-box">
                <h3>Data Ordine</h3>
                <p>${ordine.data}</p>
            </div>
            <div class="info-box">
                <h3>Stato</h3>
                <p>${ordine.stato}</p>
            </div>
            <div class="info-box">
                <h3>Metodo Pagamento</h3>
                <p>${ordine.metodoPagamento}</p>
            </div>
            <div class="info-box">
                <h3>Spedizione</h3>
                <p>${ordine.indirizzo}<br>${ordine.cap} ${ordine.citta}</p>
            </div>
        </div>

        <h3 class="products-title">Prodotti Acquistati</h3>
        <table class="styled-table">
            <thead>
            <tr>
                <th>Prodotto</th>
                <th style="text-align: center;">Quantità</th>
                <th style="text-align: right;">Prezzo Unitario</th>
                <th style="text-align: right;">Subtotale</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${ordine.prodottiAcquistati}" var="entry">
                <tr>
                    <td class="product-name">${entry.key.marca} ${entry.key.nome}</td>
                    <td style="text-align: center;">${entry.value}</td>
                    <td style="text-align: right;">${entry.key.prezzo} €</td>
                    <td style="text-align: right; font-weight: bold;">${entry.key.prezzo * entry.value} €</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <div class="total-footer">
            Totale Ordine: <strong>${ordine.totale} €</strong>
        </div>

        <div>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.storicoOrdini" class="btn-outline">← Torna ai Tuoi Ordini</a>
        </div>

    </div>
</main>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>