<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Il Tuo Carrello - Strumenti Musicali</title>

    <%-- Resource Hints per l'ottimizzazione delle performance --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS E RESPONSIVE TABLE DESIGN
         ==================================================================== --%>
    <style>
        .cart-wrapper { max-width: 1000px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .cart-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .cart-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        /* Data Grid Pattern per il riepilogo articoli */
        .styled-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; }
        .styled-table th, .styled-table td { padding: 15px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; text-transform: uppercase; font-size: 0.85em; letter-spacing: 0.5px; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; }
        .product-name { font-weight: bold; color: #333; }

        /* Box aggregatore per il Totale Economico */
        .cart-total-box { background-color: #f8f9fa; padding: 25px; border-radius: 8px; text-align: right; border: 1px solid #eaeaea; }
        .cart-total-box h3 { margin-top: 0; color: #555; font-size: 1.1em; }
        .cart-total-amount { font-size: 2em; color: #28a745; font-weight: bold; margin-bottom: 20px; }

        /* Call-to-Action (CTA) Buttons */
        .btn-action { display: inline-block; padding: 12px 25px; border-radius: 8px; font-weight: bold; text-decoration: none; transition: all 0.3s; border: none; cursor: pointer; }
        .btn-remove { background: #dc3545; color: white; padding: 8px 12px; border-radius: 6px; }
        .btn-remove:hover { background: #c82333; }
        .btn-continue { background-color: white; color: #6c757d; border: 2px solid #ced4da; }
        .btn-continue:hover { background-color: #e9ecef; color: #495057; }
        .btn-checkout { background-color: #ff9900; color: white; font-size: 1.1em; }
        .btn-checkout:hover { background-color: #e68a00; transform: translateY(-2px); }

        /* ====================================================================
           RWD: RESPONSIVE WEB DESIGN PER TABELLE
           ==================================================================== */
        @media (max-width: 768px) {
            /* Le tabelle standard "esplodono" sui dispositivi mobile.
               Per evitare lo scroll orizzontale, forziamo gli elementi <table>, <tr> e <td>
               a comportarsi come blocchi (display: block), impilandoli verticalmente. */
            .styled-table, .styled-table tbody, .styled-table tr, .styled-table td { display: block; width: 100%; text-align: left !important; }
            .styled-table th { display: none; } /* Nasconde le intestazioni orizzontali */
            .styled-table tr { margin-bottom: 20px; border: 1px solid #eaeaea; border-radius: 8px; padding: 10px; }
            .styled-table td { border-bottom: none; border-top: 1px solid #eaeaea; }
            .styled-table td:first-child { border-top: none; }
            .cart-total-box { text-align: center; }
        }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="cart-wrapper">
    <div class="cart-card">
        <h1>Il Tuo Carrello</h1>

        <%-- ====================================================================
             3. LOGICA DI PRESENTAZIONE (UX: Empty State Pattern)
             ==================================================================== --%>
        <c:choose>
            <%-- Estrae l'oggetto Carrello (Rich Domain Model) direttamente dal Session Scope.
                 Se la mappa interna 'prodottiConQuantita' è vuota, scatta questo blocco. --%>
            <c:when test="${empty sessionScope.carrello.prodottiConQuantita}">
                <div style="text-align: center; padding: 50px 0;">
                    <div style="font-size: 4em; margin-bottom: 20px;">🛒</div>
                    <h2 style="color: #666;">Il tuo carrello è attualmente vuoto.</h2>
                    <p style="color: #888; margin-bottom: 30px;">Scopri i nostri prodotti e trova lo strumento perfetto per te!</p>
                        <%-- CTA per reinserire l'utente nel funnel di acquisto --%>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-action btn-checkout">Torna al Catalogo</a>
                </div>
            </c:when>

            <%-- ====================================================================
                 4. DATA BINDING E ITERAZIONE SU MAPPE (java.util.Map)
                 ==================================================================== --%>
            <c:otherwise>
                <table class="styled-table">
                    <thead>
                    <tr>
                        <th>Prodotto</th>
                        <th style="text-align: center;">Quantità</th>
                        <th style="text-align: right;">Prezzo Singolo</th>
                        <th style="text-align: right;">Subtotale</th>
                        <th style="text-align: center;">Rimuovi</th>
                    </tr>
                    </thead>
                    <tbody>
                        <%-- Il JSTL <c:forEach> su una Mappa genera oggetti di tipo Map.Entry.
                             Ogni iterazione ('entry') possiede una 'key' (Strumento) e una 'value' (Integer, la quantità). --%>
                    <c:forEach items="${sessionScope.carrello.prodottiConQuantita}" var="entry">
                        <tr>
                                <%-- Accesso ai getter dell'oggetto Strumento usato come Chiave --%>
                            <td class="product-name">${entry.key.marca} - ${entry.key.nome}</td>

                                <%-- Accesso al Valore della mappa (Quantità) --%>
                            <td style="text-align: center; font-weight: bold;">${entry.value}</td>

                            <td style="text-align: right; color: #666;">${entry.key.prezzo} €</td>

                                <%-- CALCOLO A RUNTIME (EL Math):
                                     La Expression Language è in grado di eseguire operazioni matematiche on-the-fly. --%>
                            <td style="text-align: right; font-weight: bold; color: #ff9900;">${entry.key.prezzo * entry.value} €</td>

                            <td style="text-align: center;">
                                    <%-- ====================================================================
                                         5. AZIONE DI RIMOZIONE (Idempotenza via POST)
                                         ==================================================================== --%>
                                    <%-- Rimuovere un prodotto altera lo stato del carrello in sessione/cookie.
                                         Pertanto si utilizza rigorosamente un form POST. --%>
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.remove" method="POST" style="margin: 0;">
                                    <input type="hidden" name="prodottoId" value="${entry.key.id}">
                                    <button type="submit" class="btn-action btn-remove">✕</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>

                <%-- ====================================================================
                     6. RIEPILOGO E FLUSSO DI CASSA (Checkout)
                     ==================================================================== --%>
                <div class="cart-total-box">
                    <h3>Totale Carrello</h3>
                        <%-- Invoca il metodo getTotale() dell'oggetto Carrello, delegando la Business Logic al Model --%>
                    <div class="cart-total-amount">${sessionScope.carrello.totale} €</div>

                    <div style="display: flex; justify-content: flex-end; align-items: center; flex-wrap: wrap; gap: 15px;">
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-action btn-continue">Continua lo Shopping</a>
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.viewCheckout" class="btn-action btn-checkout">Procedi all'Acquisto ➔</a>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>