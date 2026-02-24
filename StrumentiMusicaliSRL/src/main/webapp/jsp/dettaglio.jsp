<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>${not empty strumento ? strumento.nome : 'Prodotto'} - Dettaglio</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <style>
        /* Layout Pagina Dettaglio */
        .detail-wrapper { max-width: 1000px; margin: 60px auto; padding: 0 20px; }
        .back-link { display: inline-block; margin-bottom: 20px; color: #007bff; text-decoration: none; font-weight: bold; transition: color 0.2s; }
        .back-link:hover { color: #0056b3; text-decoration: underline; }

        .product-detail-container { display: flex; gap: 50px; background: #fff; padding: 40px; border-radius: 10px; box-shadow: 0 5px 15px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        /* Immagine a sinistra */
        .detail-image-box { flex: 1; display: flex; justify-content: center; align-items: center; background: #f8f9fa; border-radius: 8px; padding: 20px; }
        .detail-image-box img { max-width: 100%; max-height: 400px; object-fit: contain; transition: transform 0.3s ease; }
        .detail-image-box img:hover { transform: scale(1.05); }

        /* Informazioni a destra */
        .detail-info-box { flex: 1; display: flex; flex-direction: column; justify-content: center; }
        .detail-marca { color: #888; font-size: 1.1em; text-transform: uppercase; letter-spacing: 1px; margin-bottom: 5px; font-weight: bold; }
        .detail-title { color: #333; font-size: 2.5em; margin-bottom: 15px; margin-top: 0; line-height: 1.2; }
        .detail-desc { color: #555; font-size: 1.1em; line-height: 1.6; margin-bottom: 30px; }
        .detail-prezzo { font-size: 2.2em; color: #28a745; font-weight: bold; margin-bottom: 20px; }

        /* Bottone Carrello Stile "Vetrina" */
        .btn-cart { width: 100%; padding: 15px; background-color: #ff9900; color: #fff; border: none; border-radius: 5px; font-size: 1.2em; font-weight: bold; cursor: pointer; transition: background-color 0.2s; display: flex; align-items: center; justify-content: center; gap: 10px; }
        .btn-cart:hover:not(:disabled) { background-color: #e68a00; }
        .btn-cart:disabled { background-color: #ccc; cursor: not-allowed; }

        /* Box Quantità */
        .quantita-group { display: flex; align-items: center; gap: 15px; margin-bottom: 20px; }
        .quantita-group label { font-weight: bold; color: #333; font-size: 1.1em; }
        .quantita-group input { width: 80px; padding: 10px; border: 1px solid #ccc; border-radius: 5px; font-size: 1.1em; text-align: center; }

        /* Badges Disponibilità */
        .badge-disp { display: inline-block; padding: 6px 12px; border-radius: 5px; font-weight: bold; font-size: 0.9em; margin-bottom: 20px; }
        .badge-verde { background: #d4edda; color: #155724; border: 1px solid #c3e6cb; }
        .badge-rosso { background: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>

<main>
    <div class="detail-wrapper">
        <a href="javascript:history.back()" class="back-link">← Torna indietro</a>

        <c:choose>
            <c:when test="${empty strumento}">
                <div style="text-align: center; padding: 50px; background: #f8f9fa; border-radius: 8px;">
                    <h2>Prodotto non trovato.</h2>
                    <p>Potrebbe essere stato rimosso o l'URL non è corretto.</p>
                </div>
            </c:when>

            <c:otherwise>
                <div class="product-detail-container">

                    <div class="detail-image-box">
                        <c:choose>
                            <c:when test="${not empty strumento.urlImmagine}">
                                <img src="${pageContext.request.contextPath}/${strumento.urlImmagine}" alt="${strumento.nome}">
                            </c:when>
                            <c:otherwise>
                                <img src="${pageContext.request.contextPath}/images/placeholder.jpg" alt="Immagine non disponibile">
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="detail-info-box">
                        <div class="detail-marca">${strumento.marca}</div>
                        <h1 class="detail-title">${strumento.nome}</h1>

                        <c:choose>
                            <c:when test="${strumento.quantitaDisponibile > 0}">
                                <div class="badge-disp badge-verde">✓ Disponibile (${strumento.quantitaDisponibile} pezzi)</div>
                            </c:when>
                            <c:otherwise>
                                <div class="badge-disp badge-rosso">✗ Attualmente Esaurito</div>
                            </c:otherwise>
                        </c:choose>

                        <div class="detail-prezzo">${strumento.prezzo} €</div>

                        <div class="detail-desc">
                                ${not empty strumento.descrizione ? strumento.descrizione : 'Uno strumento musicale eccezionale, progettato per offrire le migliori prestazioni sonore. Materiali di alta qualità per garantirti affidabilità e durabilità nel tempo. Scopri il vero piacere di suonare.'}
                        </div>

                        <c:if test="${sessionScope.utenteLoggato.ruolo != 'admin'}">
                            <form action="${pageContext.request.contextPath}/Dispatcher" method="POST">
                                <input type="hidden" name="controllerAction" value="CartManagement.add">
                                <input type="hidden" name="prodottoId" value="${strumento.id}">

                                <div class="quantita-group">
                                    <label for="qty">Quantità:</label>
                                    <input type="number" id="qty" name="quantita" value="1" min="1" max="${strumento.quantitaDisponibile > 0 ? strumento.quantitaDisponibile : 1}" ${strumento.quantitaDisponibile == 0 ? 'disabled' : ''}>
                                </div>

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

<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>