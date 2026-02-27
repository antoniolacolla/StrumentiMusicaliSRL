<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <%-- Tag Title SEO-friendly per la Homepage --%>
    <title>Benvenuto su Strumenti Musicali</title>

    <%-- Resource Hints per l'ottimizzazione del rendering tipografico (Performance) --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap" rel="stylesheet">

    <%-- Inclusione del CSS Globale (contiene la logica base di impaginazione e variabili colore) --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">
    <%-- ====================================================================
         2. SCOPED CSS (Stili specifici della Homepage)
         ==================================================================== --%>
    <style>
        /* Contenitore di contenimento per impedire l'espansione eccessiva su schermi Ultra-Wide */
        .vetrina-wrapper { max-width: 1200px; margin: 60px auto 40px auto; padding: 0 20px; }

        /* UI Pattern: Section Header con accento visivo (pseudo-elemento ::after) */
        .section-title { text-align: center; margin-bottom: 40px; font-size: 2.4em; color: #333; }
        .section-title::after { content: ''; display: block; width: 80px; height: 4px; background: #ff9900; margin: 15px auto 0; border-radius: 2px; }

        /* Primary Call-to-Action (CTA) della Hero Section */
        .btn-hero { display: inline-block; padding: 15px 35px; background-color: #ff9900; color: white; border-radius: 50px; font-weight: bold; font-size: 1.1em; transition: all 0.3s; margin-top: 20px; text-decoration: none; }

        /* Micro-interazione avanzata: sollevamento (translateY) e bagliore diffuso (box-shadow) all'hover */
        .btn-hero:hover { background-color: #e68a00; transform: translateY(-3px); box-shadow: 0 6px 20px rgba(255, 153, 0, 0.4); color: white; }

        /* Stile del Bottone Acquisto Rapido (Override locale rispetto allo standard) */
        .btn-cart { width: 100%; padding: 12px; background-color: #ff9900; color: white; border: none; border-radius: 6px; font-weight: bold; font-size: 1em; cursor: pointer; transition: background 0.3s; margin-top: 15px; }
        .btn-cart:hover { background-color: #e68a00; }

        /* Affordance: Feedback visivo di disabilitazione per prodotti esauriti */
        .btn-cart:disabled { background-color: #ccc; cursor: not-allowed; }
    </style>
</head>
<body>
<%-- ====================================================================
     3. COMPOSIZIONE DELLA PAGINA (Include Pattern)
     ==================================================================== --%>
<%-- Delega il rendering della barra di navigazione al frammento header.jsp --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main>
    <%-- ====================================================================
         4. PATTERN ABOVE-THE-FOLD (Hero Section)
         ==================================================================== --%>
    <%-- La Hero Section (definita nel CSS globale) accoglie l'utente con un'immagine
         emozionale, una Value Proposition chiara ("Spedizione rapida") e
         una Primary CTA che indirizza il flusso verso il catalogo completo. --%>
    <section class="hero-section">
        <h1>Suona la tua passione</h1>
        <p>Scopri la nostra selezione di chitarre, batterie, tastiere e accessori delle migliori marche. Spedizione rapida e reso gratuito.</p>
        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-hero">Scopri il Catalogo Completo</a>
    </section>

    <%-- ====================================================================
         5. DATA BINDING (Vetrina Prodotti)
         ==================================================================== --%>
    <div class="vetrina-wrapper">
        <h2 class="section-title">Prodotti in Evidenza</h2>

        <%-- La classe .product-grid (definita in style.css) implementa CSS Grid
             per affiancare le card in modo responsivo (es. 4 in Desktop, 1 in Mobile) --%>
        <div class="product-grid">

            <%-- Il Controller passa una lista filtrata ('vetrina') contenente SOLO
                 i prodotti che l'admin ha marcato con il flag booleano 'inVetrina = true' --%>
            <c:forEach items="${vetrina}" var="strumento">

                <%-- UI Pattern: Card (Riuso del componente già visto nel catalogo completo) --%>
                <div class="product-card">

                        <%-- Area Immagine con gestore degli errori (Graceful Degradation) --%>
                    <div class="product-card-image">
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${strumento.id}">
                            <img src="${pageContext.request.contextPath}/${strumento.urlImmagine}" alt="${strumento.nome}" onerror="this.src='${pageContext.request.contextPath}/images/placeholder.png'">
                        </a>
                    </div>

                        <%-- Area Anagrafica --%>
                    <div class="product-card-content">
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${strumento.id}" style="text-decoration: none;">
                            <h3>${strumento.nome}</h3>
                        </a>
                        <div class="marca">${strumento.marca}</div>
                    </div>

                        <%-- Area Transazionale --%>
                    <div>
                        <div class="prezzo">${strumento.prezzo} €</div>

                            <%-- View-Level RBAC: Nasconde i bottoni di acquisto se l'utente è un admin --%>
                        <c:if test="${sessionScope.utenteLoggato.ruolo != 'admin'}">

                            <%-- Operazione di State Mutation: Aggiunta al carrello via POST --%>
                            <form action="${pageContext.request.contextPath}/Dispatcher" method="POST" style="margin: 0;">
                                <input type="hidden" name="controllerAction" value="CartManagement.add">
                                <input type="hidden" name="prodottoId" value="${strumento.id}">

                                    <%-- Dalla Vetrina, il click aggiunge di default 1 unità (Acquisto Rapido) --%>
                                <input type="hidden" name="quantita" value="1">

                                    <%-- Controllo di Giacenza Dinamico --%>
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

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>