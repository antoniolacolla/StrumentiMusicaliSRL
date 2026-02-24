<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Benvenuto su Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <style>
        /* Contenitore principale ben distanziato */
        .vetrina-wrapper { max-width: 1200px; margin: 60px auto 40px auto; padding: 0 20px; }

        /* Titolo "Prodotti in Evidenza" */
        .section-title { text-align: center; margin-bottom: 40px; font-size: 2.4em; color: #333; }
        .section-title::after { content: ''; display: block; width: 80px; height: 4px; background: #ff9900; margin: 15px auto 0; border-radius: 2px; }

        /* Nuovo Bottone Hero (Arancione e coerente) */
        .btn-hero {
            display: inline-block;
            background-color: #ff9900;
            color: #ffffff !important;
            padding: 16px 45px;
            border-radius: 50px;
            font-size: 1.25em;
            font-weight: bold;
            text-decoration: none;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(255, 153, 0, 0.4);
            margin-top: 15px;
        }
        .btn-hero:hover {
            background-color: #e68a00;
            transform: translateY(-3px);
            box-shadow: 0 6px 20px rgba(255, 153, 0, 0.6);
        }

        /* Nuova Griglia Prodotti (Stile Catalogo) */
        .products-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: 25px; }
        .product-card { background: white; border: 1px solid #eaeaea; border-radius: 8px; padding: 20px; text-align: center; transition: transform 0.2s, box-shadow 0.2s; display: flex; flex-direction: column; justify-content: space-between; }
        .product-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
        .product-card img { max-width: 100%; height: 200px; object-fit: contain; margin-bottom: 15px; transition: opacity 0.2s; }
        .product-card img:hover { opacity: 0.8; }
        .product-card h3 { margin: 10px 0; color: #333; font-size: 1.1em; }
        .product-card .marca { color: #888; font-size: 0.9em; margin-bottom: 10px; }
        .product-card .prezzo { font-weight: bold; font-size: 1.3em; color: #28a745; margin-bottom: 15px; }

        /* Bottone Carrello Stile "Vetrina" */
        .btn-cart { width: 100%; padding: 12px; background-color: #ff9900; color: #fff; border: none; border-radius: 5px; font-size: 1em; font-weight: bold; cursor: pointer; transition: background-color 0.2s; display: flex; align-items: center; justify-content: center; gap: 8px; }
        .btn-cart:hover:not(:disabled) { background-color: #e68a00; }
        .btn-cart:disabled { background-color: #ccc; cursor: not-allowed; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>

<div class="hero-section">
    <h1>La Musica Inizia Qui</h1>
    <p>Esplora la nostra selezione dei migliori strumenti musicali per professionisti e amatori.</p>
    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-hero">Scopri il Catalogo</a>
</div>

<main>
    <div class="vetrina-wrapper">
        <h2 class="section-title">Prodotti in Evidenza</h2>

        <div class="products-grid">
            <c:forEach items="${vetrina}" var="strumento">
                <div class="product-card">
                    <div>
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${strumento.id}">
                            <c:choose>
                                <c:when test="${not empty strumento.urlImmagine}">
                                    <img src="${pageContext.request.contextPath}/${strumento.urlImmagine}" alt="${strumento.nome}">
                                </c:when>
                                <c:otherwise>
                                    <img src="${pageContext.request.contextPath}/images/placeholder.jpg" alt="Immagine non disponibile">
                                </c:otherwise>
                            </c:choose>
                        </a>

                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${strumento.id}" style="text-decoration: none;">
                            <h3>${strumento.nome}</h3>
                        </a>
                        <div class="marca">${strumento.marca}</div>
                    </div>

                    <div>
                        <div class="prezzo">${strumento.prezzo} €</div>

                        <c:if test="${sessionScope.utenteLoggato.ruolo != 'admin'}">
                            <form action="${pageContext.request.contextPath}/Dispatcher" method="POST" style="margin: 0;">
                                <input type="hidden" name="controllerAction" value="CartManagement.add">
                                <input type="hidden" name="prodottoId" value="${strumento.id}">
                                <input type="hidden" name="quantita" value="1">

                                <button type="submit" class="btn-cart" ${strumento.quantitaDisponibile > 0 ? '' : 'disabled'}>
                                        ${strumento.quantitaDisponibile > 0 ? '🛒 Aggiungi al Carrello' : '🚫 Esaurito'}
                                </button>
                            </form>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</main>

<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>