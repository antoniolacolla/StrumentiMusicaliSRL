<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Il Tuo Carrello - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { background-color: #f8f9fa; }
        .cart-wrapper { max-width: 1000px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .cart-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .cart-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        .styled-table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        .styled-table th, .styled-table td { padding: 16px; text-align: left; border-bottom: 1px solid #eaeaea; }
        .styled-table th { background-color: #f8f9fa; color: #555; font-weight: 600; border-top: 1px solid #eaeaea; }
        .styled-table td { color: #444; vertical-align: middle; }
        .product-name { font-weight: bold; color: #333; font-size: 1.1em; }

        .qty-input { width: 60px; padding: 8px; border: 1px solid #ccc; border-radius: 6px; text-align: center; font-size: 1em; }

        .btn-action { display: inline-block; padding: 8px 16px; border: none; border-radius: 6px; font-weight: bold; cursor: pointer; transition: all 0.2s; text-decoration: none; }
        .btn-update { background: #e9ecef; color: #495057; }
        .btn-update:hover { background: #dee2e6; }
        .btn-remove { background: #fff; color: #dc3545; border: 1px solid #dc3545; }
        .btn-remove:hover { background: #dc3545; color: white; }

        .cart-total-box { background: #f8fbff; border: 1px solid #b8daff; padding: 25px; border-radius: 8px; margin-top: 30px; text-align: right; }
        .cart-total-box h3 { margin: 0 0 10px 0; color: #333; font-size: 1.2em; }
        .cart-total-amount { font-size: 2em; font-weight: bold; color: #28a745; margin-bottom: 20px; }

        .btn-checkout { background: #ff9900; color: white; padding: 15px 30px; font-size: 1.2em; border-radius: 8px; display: inline-block; width: auto; }
        .btn-checkout:hover { background: #e68a00; transform: translateY(-2px); }
        .btn-continue { background: white; color: #6c757d; border: 2px solid #ced4da; padding: 13px 25px; font-size: 1.1em; border-radius: 8px; margin-right: 15px; }
        .btn-continue:hover { background: #e9ecef; }

        .empty-cart { text-align: center; padding: 60px 20px; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="cart-wrapper">
    <div class="cart-card">
        <h1>Il Tuo Carrello 🛒</h1>

        <c:choose>
            <c:when test="${empty sessionScope.carrello.prodottiConQuantita}">
                <div class="empty-cart">
                    <h3 style="color: #666; margin-bottom: 20px;">Il tuo carrello è attualmente vuoto.</h3>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-action btn-checkout">Scopri i nostri prodotti</a>
                </div>
            </c:when>
            <c:otherwise>
                <table class="styled-table">
                    <thead>
                    <tr>
                        <th>Prodotto</th>
                        <th style="text-align: center;">Quantità</th>
                        <th style="text-align: right;">Prezzo Unit.</th>
                        <th style="text-align: right;">Subtotale</th>
                        <th style="text-align: center;">Rimuovi</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${sessionScope.carrello.prodottiConQuantita}" var="entry">
                        <tr>
                            <td class="product-name">${entry.key.nome}</td>
                            <td style="text-align: center;">
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.update" method="POST" style="display: flex; gap: 5px; justify-content: center; align-items: center; margin: 0;">
                                    <input type="hidden" name="prodottoId" value="${entry.key.id}">
                                    <input type="number" name="quantita" value="${entry.value}" min="1" max="${entry.key.quantitaDisponibile}" class="qty-input">
                                    <button type="submit" class="btn-action btn-update">↻</button>
                                </form>
                            </td>
                            <td style="text-align: right;">${entry.key.prezzo} €</td>
                            <td style="text-align: right; font-weight: bold; color: #333;">${entry.key.prezzo * entry.value} €</td>
                            <td style="text-align: center;">
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.remove" method="POST" style="margin: 0;">
                                    <input type="hidden" name="prodottoId" value="${entry.key.id}">
                                    <button type="submit" class="btn-action btn-remove">✕</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>

                <div class="cart-total-box">
                    <h3>Totale Carrello</h3>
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
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>