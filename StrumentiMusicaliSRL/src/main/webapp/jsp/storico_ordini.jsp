<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Storico Ordini - Strumenti Musicali</title>

    <%-- Resource Hints per l'ottimizzazione del caricamento font --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS E RESPONSIVE TABLE PATTERN
         ==================================================================== --%>
    <style>
        /* Layout Strutturale della Card */
        .orders-wrapper { max-width: 1000px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .orders-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .orders-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        /* Stile base della Data Grid (Tabella Desktop) */
        .styled-table { width: 100%; border-collapse: collapse; }
        .styled-table th, .styled-table td { padding: 15px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; text-transform: uppercase; font-size: 0.85em; letter-spacing: 0.5px; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; } /* Affordance al passaggio del mouse */

        /* Evidenziazione cromatica dati sensibili */
        .order-id { font-weight: bold; color: #007bff; }
        .order-total { font-weight: bold; color: #28a745; font-size: 1.1em; }

        /* UI Pattern: State Indicators (Badge di stato semantici) */
        .status-badge { display: inline-block; padding: 6px 12px; border-radius: 50px; font-size: 0.85em; font-weight: bold; text-transform: uppercase; }
        .status-in-elaborazione { background-color: #fff3cd; color: #856404; }
        .status-spedito { background-color: #cce5ff; color: #004085; }
        .status-consegnato { background-color: #d4edda; color: #155724; }
        .status-annullato { background-color: #f8d7da; color: #721c24; }

        /* Pulsante secondario (Outline Pattern) per la navigazione al dettaglio */
        .btn-action { background: #f8f9fa; color: #007bff; border: 1px solid #007bff; padding: 8px 16px; border-radius: 6px; text-decoration: none; font-size: 0.9em; font-weight: bold; transition: all 0.3s; }
        .btn-action:hover { background: #007bff; color: white; }

        /* ====================================================================
           RWD: RESPONSIVE DATA-LABEL PATTERN (Per schermi < 768px)
           ==================================================================== */
        @media (max-width: 768px) {
            /* 1. Distrugge la struttura tabellare nativa forzando il display: block */
            .styled-table, .styled-table tbody, .styled-table tr, .styled-table td { display: block; width: 100%; }

            /* 2. Nasconde l'intestazione orizzontale classica (sarebbe illeggibile) */
            .styled-table th { display: none; }

            /* 3. Trasforma ogni riga <tr> in una "Card" isolata */
            .styled-table tr { margin-bottom: 20px; border: 1px solid #eaeaea; border-radius: 8px; padding: 10px; }

            /* 4. Allinea il contenuto a destra, lasciando spazio a sinistra (padding-left: 50%) */
            .styled-table td { text-align: right; padding-left: 50%; position: relative; border-bottom: 1px solid #eee; }

            /* 5. MAGIA CSS: Inietta dinamicamente il contenuto dell'attributo HTML 'data-label'
                  creando un'intestazione "virtuale" sulla sinistra del campo. */
            .styled-table td::before { content: attr(data-label); position: absolute; left: 10px; font-weight: bold; color: #555; text-transform: uppercase; font-size: 0.8em; }

            .styled-table td:last-child { border-bottom: none; text-align: center; padding-left: 10px; padding-top: 15px; }
        }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="orders-wrapper">
    <div class="orders-card">
        <h1>I Tuoi Ordini</h1>

        <%-- ====================================================================
             3. LOGICA DI FLUSSO (Empty State / Zero Data Pattern)
             ==================================================================== --%>
        <c:choose>
            <%-- Scenario: Utente appena registrato senza acquisti pregressi --%>
            <c:when test="${empty listaOrdini}">
                <div style="text-align: center; padding: 40px 0;">
                    <div style="font-size: 4em; margin-bottom: 20px;">📦</div>
                    <h2 style="color: #666;">Non hai ancora effettuato ordini.</h2>
                    <p style="color: #888; margin-bottom: 30px;">Visita il nostro catalogo e fai il tuo primo acquisto!</p>
                        <%-- Cross-linking: Non lasciare l'utente in un vicolo cieco, indirizzalo al catalogo --%>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-action" style="background: #ff9900; color: white; border-color: #ff9900;">Vai al Catalogo</a>
                </div>
            </c:when>

            <%-- ====================================================================
                 4. DATA GRID DEGLI ORDINI (Master View)
                 ==================================================================== --%>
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
                        <%-- Il Controller garantisce che questa lista contenga SOLO gli ordini
                             appartenenti all'ID dell'utente attualmente in Sessione (Sicurezza) --%>
                    <c:forEach items="${listaOrdini}" var="ordine">
                        <tr>
                                <%-- ATTRIBUTO DATA-LABEL: Essenziale per la Media Query CSS vista in alto.
                                     Su Desktop è invisibile, su Mobile viene catturato da attr(data-label). --%>
                            <td data-label="ID Ordine" class="order-id">#${ordine.id}</td>
                            <td data-label="Data">${ordine.data}</td>
                            <td data-label="Totale" class="order-total">${ordine.totale} €</td>
                            <td data-label="Stato">
                                    <%-- Manipolazione stringhe EL per generare la classe CSS corretta --%>
                                <span class="status-badge status-${ordine.stato.toLowerCase().replace(' ', '-')}">${ordine.stato}</span>
                            </td>
                            <td data-label="Azioni" style="text-align: right;">
                                    <%-- MASTER-DETAIL ROUTING: Passa l'ID univoco per caricare la pagina 'Dettaglio' --%>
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

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>