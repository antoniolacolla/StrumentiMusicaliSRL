<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Catalogo Prodotti</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        /* Layout Strutturale */
        .catalog-container { display: flex; gap: 30px; max-width: 1200px; margin: 40px auto; padding: 0 20px; align-items: flex-start; }

        /* Sidebar Filtri & Ordinamento */
        .filters-sidebar { width: 280px; padding: 20px; background: #ffffff; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .filters-sidebar h3 { margin-top: 0; font-size: 1.3em; color: #333; margin-bottom: 15px; border-bottom: 2px solid #007bff; padding-bottom: 10px; }
        .form-group { margin-bottom: 15px; }
        .form-group label { display: block; margin-bottom: 5px; font-weight: bold; font-size: 0.9em; color: #555; }
        .form-group input[type="text"], .form-group select { width: 100%; padding: 10px; border: 1px solid #ccc; border-radius: 5px; box-sizing: border-box; font-size: 0.95em; }
        .btn-search { width: 100%; padding: 10px; background: #007bff; color: white; border: none; border-radius: 5px; font-size: 1em; cursor: pointer; transition: background 0.3s; font-weight: bold; margin-top: 5px; }
        .btn-search:hover { background: #0056b3; }
        .btn-reset { display: block; text-align: center; margin-top: 15px; color: #dc3545; text-decoration: none; font-size: 0.9em; }
        .btn-reset:hover { text-decoration: underline; }

        /* Griglia Prodotti */
        .products-area { flex: 1; }
        .products-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: 25px; }
        .product-card { background: white; border: 1px solid #eaeaea; border-radius: 8px; padding: 20px; text-align: center; transition: transform 0.2s, box-shadow 0.2s; display: flex; flex-direction: column; justify-content: space-between; }
        .product-card:hover { transform: translateY(-5px); box-shadow: 0 10px 20px rgba(0,0,0,0.1); }
        .product-card img { max-width: 100%; height: 200px; object-fit: contain; margin-bottom: 15px; transition: opacity 0.2s; }
        .product-card img:hover { opacity: 0.8; }
        .product-card h4 { margin: 10px 0; color: #333; font-size: 1.1em; transition: color 0.2s; }
        .product-card a:hover h4 { color: #007bff; }
        .product-card .marca { color: #888; font-size: 0.9em; margin-bottom: 10px; }
        .product-card .prezzo { font-weight: bold; font-size: 1.3em; color: #28a745; margin-bottom: 15px; }

        /* Bottone Carrello Stile "Vetrina" */
        .btn-cart { width: 100%; padding: 12px; background-color: #ff9900; color: #fff; border: none; border-radius: 5px; font-size: 1em; font-weight: bold; cursor: pointer; transition: background-color 0.2s; display: flex; align-items: center; justify-content: center; gap: 8px; }
        .btn-cart:hover:not(:disabled) { background-color: #e68a00; }
        .btn-cart:disabled { background-color: #ccc; cursor: not-allowed; }

        .empty-catalog { text-align: center; padding: 50px; background: #f8f9fa; border-radius: 8px; width: 100%; color: #666; }

        /* Paginazione */
        .pagination { display: flex; justify-content: center; gap: 10px; margin-top: 40px; }
        .pagination a { padding: 10px 15px; background: #ffffff; text-decoration: none; border-radius: 5px; color: #333; border: 1px solid #ddd; font-weight: bold; transition: all 0.2s; }
        .pagination a.active { background: #007bff; color: white; border-color: #007bff; }
        .pagination a:hover:not(.active) { background: #e9ecef; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main>
    <div class="catalog-container">

        <aside class="filters-sidebar">
            <h3>Filtra & Ordina</h3>
            <form action="${pageContext.request.contextPath}/Dispatcher" method="GET">
                <input type="hidden" name="controllerAction" value="CatalogManagement.viewCatalogo">

                <div class="form-group">
                    <label for="search">Cerca (Nome o Marca):</label>
                    <input type="text" id="search" name="search" value="${searchQuery}" placeholder="Es. Fender, Chitarra...">
                </div>

                <div class="form-group">
                    <label for="sort">Ordina per:</label>
                    <select id="sort" name="sort">
                        <option value="">Rilevanza</option>
                        <option value="prezzo_asc" ${currentSort == 'prezzo_asc' ? 'selected' : ''}>Prezzo: dal più basso</option>
                        <option value="prezzo_desc" ${currentSort == 'prezzo_desc' ? 'selected' : ''}>Prezzo: dal più alto</option>
                        <option value="nome_asc" ${currentSort == 'nome_asc' ? 'selected' : ''}>Nome: A - Z</option>
                        <option value="nome_desc" ${currentSort == 'nome_desc' ? 'selected' : ''}>Nome: Z - A</option>
                    </select>
                </div>

                <button type="submit" class="btn-search">Applica</button>

                <c:if test="${not empty searchQuery or not empty currentSort}">
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo" class="btn-reset">Rimuovi Filtri</a>
                </c:if>
            </form>
        </aside>

        <section class="products-area">
            <c:choose>
                <c:when test="${empty listaProdotti}">
                    <div class="empty-catalog">
                        <h3>Nessun prodotto trovato.</h3>
                        <p>Prova a modificare i parametri di ricerca o a rimuovere i filtri.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="products-grid">
                        <c:forEach items="${listaProdotti}" var="prodotto">
                            <div class="product-card">
                                <div>
                                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${prodotto.id}">
                                        <c:choose>
                                            <c:when test="${not empty prodotto.urlImmagine}">
                                                <img src="${pageContext.request.contextPath}/${prodotto.urlImmagine}" alt="${prodotto.nome}">
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${pageContext.request.contextPath}/images/placeholder.jpg" alt="Immagine non disponibile">
                                            </c:otherwise>
                                        </c:choose>
                                    </a>

                                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewDettaglio&id=${prodotto.id}" style="text-decoration: none;">
                                        <h4>${prodotto.nome}</h4>
                                    </a>
                                    <div class="marca">${prodotto.marca}</div>
                                </div>

                                <div>
                                    <div class="prezzo">${prodotto.prezzo} €</div>
                                    <form action="${pageContext.request.contextPath}/Dispatcher" method="POST" style="margin: 0;">
                                        <input type="hidden" name="controllerAction" value="CartManagement.add">
                                        <input type="hidden" name="prodottoId" value="${prodotto.id}">
                                        <input type="hidden" name="quantita" value="1">
                                        <button type="submit" class="btn-cart" ${prodotto.quantitaDisponibile > 0 ? '' : 'disabled'}>
                                                ${prodotto.quantitaDisponibile > 0 ? '🛒 Aggiungi al Carrello' : '🚫 Esaurito'}
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <c:if test="${totalPages > 1}">
                        <div class="pagination">
                            <c:forEach begin="1" end="${totalPages}" var="i">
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
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>