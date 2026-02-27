<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <%-- Titolo Dinamico (SEO & UX): Inietta l'ID dell'ordine nel Tab del browser --%>
    <title>Dettaglio Ordine #${ordine.id} - Strumenti Musicali</title>

    <%-- Resource Hints per Web Fonts --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS E DESIGN SYSTEM (Fattura UI)
         ==================================================================== --%>
    <style>
        .detail-wrapper { max-width: 1000px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .detail-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        .header-flex { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; margin-bottom: 25px; flex-wrap: wrap; gap: 15px; }
        .header-flex h1 { margin: 0; color: #333; font-size: 2em; }

        /* UI Pattern: Badge di Stato (State Indicators)
           I colori sono scelti semanticamente per indicare attesa, avanzamento, successo o errore. */
        .status-badge { display: inline-block; padding: 8px 16px; border-radius: 50px; font-size: 0.95em; font-weight: bold; text-transform: uppercase; }
        .status-in-elaborazione { background-color: #fff3cd; color: #856404; } /* Giallo (Warning/Wait) */
        .status-spedito { background-color: #cce5ff; color: #004085; }         /* Blu (Info/Progress) */
        .status-consegnato { background-color: #d4edda; color: #155724; }      /* Verde (Success) */
        .status-annullato { background-color: #f8d7da; color: #721c24; }       /* Rosso (Danger/Fail) */

        /* ====================================================================
           CSS GRID LAYOUT: Riepilogo Dati Anagrafici
           ==================================================================== */
        /* Usa 'auto-fit' e 'minmax' per creare un layout fluido senza Media Queries.
           I box si dispongono in colonna se lo schermo è < 250px, altrimenti si affiancano. */
        .info-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 20px; margin-bottom: 40px; }
        .info-box { background: #f8f9fa; padding: 20px; border-radius: 8px; border: 1px solid #eaeaea; }
        .info-box h3 { margin-top: 0; font-size: 1.1em; color: #555; margin-bottom: 10px; border-bottom: 1px solid #ddd; padding-bottom: 8px; }
        .info-box p { margin: 0; color: #333; line-height: 1.6; }

        .products-title { color: #333; font-size: 1.4em; margin-bottom: 15px; border-bottom: 2px solid #f0f0f0; padding-bottom: 10px; }

        /* Data Grid per i dettagli dell'ordine */
        .styled-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; }
        .styled-table th, .styled-table td { padding: 15px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; text-transform: uppercase; font-size: 0.85em; letter-spacing: 0.5px; border-top: 1px solid #eaeaea; }
        .product-name { font-weight: bold; color: #333; }

        .total-footer { text-align: right; font-size: 1.5em; color: #333; border-top: 2px solid #eaeaea; padding-top: 20px; margin-bottom: 30px; }
        .total-footer strong { color: #28a745; }

        .btn-outline { background: transparent; color: #6c757d; border: 2px solid #ced4da; padding: 12px 25px; border-radius: 8px; font-weight: bold; text-decoration: none; transition: all 0.3s; display: inline-block; }
        .btn-outline:hover { background: #e9ecef; color: #495057; }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="detail-wrapper">
    <div class="detail-card">

        <div class="header-flex">
            <h1>Ordine #${ordine.id}</h1>
            <%-- ====================================================================
                 3. GENERAZIONE DINAMICA DELLE CLASSI CSS (String Manipulation in EL)
                 ==================================================================== --%>
            <%-- Per mappare lo stato del database (Es. "In elaborazione") sulla corretta classe CSS
                 (Es. "status-in-elaborazione"), uso i metodi nativi Java String direttamente nella EL.
                 1. .toLowerCase() -> "in elaborazione"
                 2. .replace(' ', '-') -> "in-elaborazione"
                 In questo modo non devo scrivere 4 <c:if> diversi per i vari colori del badge. --%>
            <span class="status-badge status-${ordine.stato.toLowerCase().replace(' ', '-')}">${ordine.stato}</span>
        </div>

        <%-- ====================================================================
             4. DATI MASTER (Testata dell'Ordine)
             ==================================================================== --%>
        <div class="info-grid">
            <div class="info-box">
                <h3>Dettagli Acquisto</h3>
                <p><strong>Data:</strong> ${ordine.data}</p>
                <p><strong>Pagamento:</strong> ${ordine.metodoPagamento}</p>
            </div>
            <div class="info-box">
                <h3>Spedizione</h3>
                <p>${ordine.indirizzo}<br>${ordine.cap} ${ordine.citta}</p>
            </div>
        </div>

        <h3 class="products-title">Prodotti Acquistati</h3>

        <%-- ====================================================================
             5. DATI DETAIL (Grafo degli Oggetti e Storicizzazione)
             ==================================================================== --%>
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
            <%-- Il tag <c:forEach> itera sulla Mappa 'prodottiAcquistati'.
                 Questa mappa è stata popolata dal DAO (Master-Detail JOIN).
                 NOTA BENE: Il 'prezzo' mostrato qui non è quello attuale di catalogo,
                 ma quello *storicizzato* al momento esatto in cui l'utente ha pagato. --%>
            <c:forEach items="${ordine.prodottiAcquistati}" var="entry">
                <tr>
                    <td class="product-name">${entry.key.marca} ${entry.key.nome}</td>
                    <td style="text-align: center;">${entry.value}</td>

                        <%-- Lettura del dato dal DTO incapsulato (Chiave della mappa) --%>
                    <td style="text-align: right;">${entry.key.prezzo} €</td>

                        <%-- Calcolo del subtotale a runtime tramite operatori matematici EL --%>
                    <td style="text-align: right; font-weight: bold;">${entry.key.prezzo * entry.value} €</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <%-- Area Totali --%>
        <div class="total-footer">
            Totale Ordine: <strong>${ordine.totale} €</strong>
        </div>

        <div>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.storicoOrdini" class="btn-outline">← Torna ai Tuoi Ordini</a>
        </div>

    </div>
</main>

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>