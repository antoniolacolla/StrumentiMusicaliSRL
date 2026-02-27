<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <%-- ====================================================================
         2. DINAMICITÀ E SEO (Search Engine Optimization)
         ==================================================================== --%>
    <%-- L'operatore ternario verifica la presenza dell'oggetto 'strumento'.
         Se esiste, inietta il nome esatto della chitarra nel tag <title>.
         Questo è vitale sia per la UX (nome nel tab del browser) sia per l'indicizzazione SEO su Google. --%>
    <title>${not empty strumento ? strumento.nome : 'Prodotto'} - Dettaglio</title>

    <%-- Resource Hints per Web Fonts --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         3. SCOPED CSS (Design Pattern: Split Screen)
         ==================================================================== --%>
    <style>
        /* Contenitore principale centrato */
        .detail-wrapper { max-width: 1000px; margin: 60px auto; padding: 0 20px; }

        /* UI Pattern: Breadcrumb / Back Navigation
           Fornisce una via d'uscita chiara senza costringere l'utente a usare il tasto 'Indietro' del browser */
        .back-link { display: inline-block; margin-bottom: 20px; color: #007bff; text-decoration: none; font-weight: bold; transition: color 0.2s; }
        .back-link:hover { color: #0056b3; text-decoration: underline; }

        /* Split Screen Layout tramite Flexbox: Immagine a sinistra, Info a destra */
        .product-detail-container { display: flex; gap: 50px; background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 5px 15px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        .product-image-box { flex: 1; text-align: center; }
        .product-image-box img { max-width: 100%; border-radius: 8px; border: 1px solid #eee; padding: 10px; }

        .product-info-box { flex: 1; }

        /* Gerarchia Tipografica (Visual Hierarchy) */
        .product-info-box h1 { margin-top: 0; font-size: 2.2em; color: #333; margin-bottom: 5px; } /* Prodotto (H1: Importanza massima) */
        .product-info-box h3.brand { color: #888; font-weight: normal; margin-top: 0; margin-bottom: 20px; } /* Metadati (H3: Importanza secondaria) */

        /* Il prezzo è l'elemento visivo più in contrasto dopo l'immagine */
        .product-price { font-size: 2.5em; font-weight: bold; color: #ff9900; margin-bottom: 20px; border-bottom: 1px solid #eaeaea; padding-bottom: 20px; }
        .product-desc { line-height: 1.8; color: #555; margin-bottom: 30px; }

        /* Input Quantità personalizzato per evitare gli spinner minuscoli di default dei browser */
        .quantita-group { display: flex; align-items: center; gap: 15px; margin-bottom: 20px; }
        .quantita-group label { font-weight: bold; color: #333; }
        .quantita-group input { width: 80px; padding: 10px; font-size: 1.1em; border: 1px solid #ccc; border-radius: 6px; text-align: center; }

        /* Primary Call-to-Action (CTA) */
        .btn-cart { width: 100%; padding: 15px; background-color: #ff9900; color: white; border: none; border-radius: 6px; font-size: 1.2em; font-weight: bold; cursor: pointer; transition: background 0.3s; }
        .btn-cart:hover { background-color: #e68a00; }
        .btn-cart:disabled { background-color: #ccc; cursor: not-allowed; }

        /* RWD Breakpoint per Mobile */
        @media (max-width: 768px) {
            .product-detail-container { flex-direction: column; padding: 20px; }
        }
    </style>
</head>
<body>
<%-- Inclusione asincrona Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main>
    <div class="detail-wrapper">
        <%-- Web API History: Invoca la history del browser per tornare esattamente alla pagina precedente
             (preservando ad esempio la pagina di ricerca o i filtri del catalogo) --%>
        <a href="javascript:history.back()" class="back-link">← Torna indietro</a>

        <c:choose>
            <%-- ====================================================================
                 4. DIFESA CONTRO URL TAMPERING (Manomissione dell'URL)
                 ==================================================================== --%>
            <%-- Scenario: L'utente modifica a mano l'URL scrivendo ?id=999999.
                 Il Controller non trova il prodotto nel DB e passa un oggetto nullo alla View.
                 Senza questo controllo <c:when>, la pagina andrebbe in crash per NullPointerException (HTTP 500). --%>
            <c:when test="${empty strumento}">
                <h2>Prodotto non trovato.</h2>
            </c:when>

            <%-- Rendering del prodotto valido --%>
            <c:otherwise>
                <div class="product-detail-container">

                        <%-- Area Immagine con Graceful Degradation (onerror handler) --%>
                    <div class="product-image-box">
                        <img src="${pageContext.request.contextPath}/${strumento.urlImmagine}" alt="${strumento.nome}" onerror="this.src='${pageContext.request.contextPath}/images/placeholder.png'">
                    </div>

                    <div class="product-info-box">
                            <%-- Data Binding delle anagrafiche base --%>
                        <h1>${strumento.nome}</h1>
                        <h3 class="brand">Marca: ${strumento.marca} | Categoria: ${strumento.categoria}</h3>
                        <div class="product-price">${strumento.prezzo} €</div>

                        <div class="product-desc">
                                <%-- Fallback Copy: Se l'admin ha dimenticato di inserire la descrizione,
                                     l'operatore ternario stampa un testo segnaposto generico per non lasciare un buco bianco nella UI. --%>
                                ${not empty strumento.descrizione ? strumento.descrizione : 'Uno strumento dalle eccellenti prestazioni sonore. Materiali di alta qualità per garantirti affidabilità e durabilità nel tempo.'}
                        </div>

                            <%-- ====================================================================
                                 5. VIEW-LEVEL RBAC (Role-Based Access Control)
                                 ==================================================================== --%>
                            <%-- L'interfaccia di acquisto scompare totalmente per gli Amministratori --%>
                        <c:if test="${sessionScope.utenteLoggato.ruolo != 'admin'}">

                            <%-- Form di aggiunta al carrello (Operazione di State Mutation -> method="POST") --%>
                            <form action="${pageContext.request.contextPath}/Dispatcher" method="POST">
                                <input type="hidden" name="controllerAction" value="CartManagement.add">
                                    <%-- Trasmette l'ID del prodotto senza esporlo visivamente all'utente --%>
                                <input type="hidden" name="prodottoId" value="${strumento.id}">

                                <div class="quantita-group">
                                    <label for="qty">Quantità:</label>
                                        <%-- ====================================================================
                                             6. VALIDAZIONE HTML5 DINAMICA BASATA SULLE SCORTE
                                             ==================================================================== --%>
                                        <%-- L'attributo max="${...}" viene calcolato in base alla giacenza di magazzino.
                                             Se ci sono 3 chitarre in stock, l'HTML5 impedirà all'utente di scrivere '4' nell'input.
                                             Se lo stock è a 0, l'intero campo viene disabilitato ('disabled'). --%>
                                    <input type="number" id="qty" name="quantita" value="1" min="1"
                                           max="${strumento.quantitaDisponibile > 0 ? strumento.quantitaDisponibile : 1}"
                                        ${strumento.quantitaDisponibile == 0 ? 'disabled' : ''}>
                                </div>

                                    <%-- Affordance e Micro-copy dinamico sul bottone di acquisto --%>
                                <button type="submit" class="btn-cart" ${strumento.quantitaDisponibile > 0 ? '' : 'disabled'}>
                                        ${strumento.quantitaDisponibile > 0 ? '🛒 Aggiungi al Carrello' : '🚫 Prodotto Esaurito'}
                                </button>
                            </form>
                        </c:if>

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