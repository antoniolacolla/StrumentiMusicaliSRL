<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Catalogo Prodotti</title>

    <%-- Foglio di stile globale (condivide la definizione del .product-grid e .product-card) --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=2">

    <%-- ====================================================================
         2. SCOPED CSS E LAYOUT ARCHITETTURALE
         ==================================================================== --%>
    <style>
        /* Layout Strutturale a 2 colonne (Holy Grail Layout semplificato)
           Usa CSS Flexbox per affiancare la Sidebar dei filtri (sinistra)
           all'Area Prodotti (destra), mantenendo l'allineamento in alto (flex-start). */
        .catalog-container { display: flex; gap: 30px; max-width: 1200px; margin: 40px auto; padding: 0 20px; align-items: flex-start; }

        /* Sidebar Filtri & Ordinamento (Dimensione fissa) */
        .filters-sidebar { width: 280px; padding: 20px; background: #ffffff; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .filters-sidebar h3 { margin-top: 0; font-size: 1.3em; color: #333; margin-bottom: 15px; border-bottom: 2px solid #007bff; padding-bottom: 10px; }

        /* Controlli del Form di Ricerca */
        .form-group { margin-bottom: 15px; }
        .form-group label { display: block; margin-bottom: 5px; font-weight: bold; font-size: 0.9em; color: #555; }
        .form-group input, .form-group select { width: 100%; padding: 10px; border: 1px solid #ccc; border-radius: 6px; box-sizing: border-box; }
        .btn-filter { width: 100%; padding: 10px; background-color: #007bff; color: white; border: none; border-radius: 6px; font-weight: bold; cursor: pointer; transition: background 0.3s; margin-top: 10px; }
        .btn-filter:hover { background-color: #0056b3; }

        /* Griglia Prodotti Principale (Dimensione fluida)
           flex: 1 obbliga questo contenitore a occupare tutto lo spazio residuo lasciato dalla sidebar */
        .products-area { flex: 1; }

        /* Call-To-Action "Aggiungi al Carrello" */
        .btn-cart { width: 100%; padding: 12px; background-color: #ff9900; color: white; border: none; border-radius: 6px; font-weight: bold; cursor: pointer; transition: background 0.3s; margin-top: 15px; }
        .btn-cart:hover { background-color: #e68a00; }
        /* Pseudo-classe :disabled per fornire feedback visivo (affordance) quando lo stock è a 0 */
        .btn-cart:disabled { background-color: #ccc; cursor: not-allowed; }

        /* Design System della Paginazione (Pagination UI Pattern) */
        .pagination { display: flex; justify-content: center; margin-top: 40px; gap: 8px; }
        .pagination a { padding: 8px 14px; border: 1px solid #ddd; background: white; color: #007bff; text-decoration: none; border-radius: 6px; font-weight: bold; transition: all 0.3s; }
        .pagination a.active { background: #007bff; color: white; border-color: #007bff; }
        .pagination a:hover:not(.active) { background: #f0f0f0; }

        /* Responsive Web Design: Breakpoint per Tablet/Mobile */
        @media (max-width: 800px) {
            /* Abbandona le 2 colonne orizzontali e impila Sidebar e Prodotti verticalmente */
            .catalog-container { flex-direction: column; }
            .filters-sidebar { width: 100%; }
        }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main>
    <div class="catalog-container">

        <%-- ====================================================================
             3. URL STATE MANAGEMENT (Filtri via GET)
             ==================================================================== --%>
        <%-- La Sidebar utilizza un form con method="GET".
             Questa è una best practice fondamentale: la ricerca non altera il database (Idempotenza),
             e incapsulando i parametri nell'URL (?search=Fender&sort=prezzo_asc),
             permettiamo all'utente di salvare la ricerca nei Segnalibri (Bookmarking)
             o condividerla con un amico (Shareable URLs). --%>
        <aside class="filters-sidebar">
            <h3>Ricerca & Ordina</h3>
            <form action="${pageContext.request.contextPath}/Dispatcher" method="GET">
                <input type="hidden" name="controllerAction" value="CatalogManagement.viewCatalogo">

                <div class="form-group">
                    <label for="search">Cerca per nome/marca:</label>
                    <%-- Pre-compilazione dinamica del campo per mantenere il contesto della ricerca --%>
                    <input type="text" id="search" name="search" value="${searchQuery}" placeholder="es. Fender...">
                </div>

                <div class="form-group">
                    <label for="sort">Ordina per:</label>
                    <%-- Data-Driven Selection: L'operatore ternario seleziona automaticamente
                         l'opzione in base al parametro 'currentSort' passato dal Controller --%>
                    <select id="sort" name="sort">
                        <option value="">Nessun ordine</option>
                        <option value="prezzo_asc" ${currentSort == 'prezzo_asc' ? 'selected' : ''}>Prezzo: dal più basso</option>
                        <option value="prezzo_desc" ${currentSort == 'prezzo_desc' ? 'selected' : ''}>Prezzo: dal più alto</option>
                        <option value="nome_asc" ${currentSort == 'nome_asc' ? 'selected' : ''}>Nome: A-Z</option>
                        <option value="nome_desc" ${currentSort == 'nome_desc' ? 'selected' : ''}>Nome: Z-A</option>
                    </select>
                </div>

                <button type="submit" class="btn-filter">Applica</button>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" style="display:block; text-align:center; margin-top:10px; font-size:0.9em; color:#888;">Resetta Filtri</a>
            </form>
        </aside>

        <%-- ====================================================================
             4. AREA PRODOTTI E RESILIENZA UI
             ==================================================================== --%>
        <section class="products-area">

            <%-- Gestione dell'Empty State (Es. Ricerca che non produce risultati) --%>
            <c:choose>
                <c:when test="${empty listaProdotti}">
                    <div style="text-align: center; padding: 50px; background: white; border-radius: 10px; border: 1px solid #eaeaea;">
                        <h2 style="color: #666;">Nessun prodotto trovato.</h2>
                        <p>Prova a cambiare i termini di ricerca.</p>
                    </div>
                </c:when>

                <%-- Rendering del Set di Risultati --%>
                <c:otherwise>
                    <div class="product-grid">
                        <c:forEach items="${listaProdotti}" var="prodotto">
                            <div class="product-card">
                                <div class="product-card-image">
                                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${prodotto.id}">
                                            <%-- RESILIENZA DELLE IMMAGINI (Graceful Degradation)
                                                 L'attributo 'onerror' esegue un fallback in JavaScript: se l'immagine fisica
                                                 sul server è stata cancellata o il path è corrotto, il browser carica
                                                 automaticamente una 'placeholder.png', evitando all'utente di vedere l'icona rotta. --%>
                                        <img src="${pageContext.request.contextPath}/${prodotto.urlImmagine}" alt="${prodotto.nome}" onerror="this.src='${pageContext.request.contextPath}/images/placeholder.png'">
                                    </a>
                                </div>
                                <div class="product-card-content">
                                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${prodotto.id}" style="text-decoration: none;">
                                        <h3>${prodotto.nome}</h3>
                                    </a>
                                    <div class="marca">${prodotto.marca}</div>
                                </div>
                                <div>
                                    <div class="prezzo">${prodotto.prezzo} €</div>

                                        <%-- ====================================================================
                                             5. VIEW-LEVEL RBAC E GESTIONE SCORTE
                                             ==================================================================== --%>
                                        <%-- Regola di Business: Un Amministratore non deve poter acquistare prodotti.
                                             Se l'utente loggato è 'admin', il bottone "Aggiungi al carrello" non viene proprio renderizzato nel DOM. --%>
                                    <c:if test="${sessionScope.utenteLoggato.ruolo != 'admin'}">

                                        <%-- Action POST per la mutazione di stato (aggiunta in sessione) --%>
                                        <form action="${pageContext.request.contextPath}/Dispatcher" method="POST" style="margin: 0;">
                                            <input type="hidden" name="controllerAction" value="CartManagement.add">
                                            <input type="hidden" name="prodottoId" value="${prodotto.id}">
                                            <input type="hidden" name="quantita" value="1">

                                                <%-- Operatori Ternari per il comportamento del bottone:
                                                     Se scorte > 0: Bottone attivo, testo "Aggiungi al Carrello".
                                                     Se scorte = 0: Viene iniettato l'attributo HTML 'disabled', testo "Esaurito". --%>
                                            <button type="submit" class="btn-cart" ${prodotto.quantitaDisponibile > 0 ? '' : 'disabled'}>
                                                    ${prodotto.quantitaDisponibile > 0 ? '🛒 Aggiungi al Carrello' : '🚫 Esaurito'}
                                            </button>
                                        </form>
                                    </c:if>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <%-- ====================================================================
                         6. ALGORITMO DI PAGINAZIONE (Information Retrieval)
                         ==================================================================== --%>
                    <%-- La paginazione appare SOLO se le pagine totali (calcolate dal Controller) sono > 1 --%>
                    <c:if test="${totalPages > 1}">
                        <div class="pagination">
                                <%-- Ciclo For incrementale standard: da 1 fino al numero totale di pagine --%>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <%-- CONSERVAZIONE DELLO STATO NELL'URL
                                     Quando si cambia pagina (es. cliccando '2'), non dobbiamo perdere la ricerca in corso.
                                     Uso la EL (.concat) per concatenare dinamicamente i parametri '&search' e '&sort'
                                     solo se l'utente li aveva precedentemente valorizzati. --%>
                                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo&page=${i}${not empty searchQuery ? '&search='.concat(searchQuery) : ''}${not empty currentSort ? '&sort='.concat(currentSort) : ''}"
                                   class="${i == currentPage ? 'active' : ''}">
                                        ${i}
                                </a>
                            </c:forEach>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>

        </section>
    </div>
</main>

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>