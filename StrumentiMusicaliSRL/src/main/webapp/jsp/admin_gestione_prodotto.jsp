<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>${empty prodotto ? 'Aggiungi Prodotto' : 'Modifica Prodotto'} - Admin</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { background-color: #f8f9fa; }
        .admin-wrapper { max-width: 850px; margin: 40px auto; padding: 0 20px; }
        .admin-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        .admin-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        /* Griglia Form */
        .form-row { display: flex; gap: 20px; margin-bottom: 20px; }
        .form-row .form-group { flex: 1; margin-bottom: 0; }

        .form-group { margin-bottom: 25px; }
        .form-group label { display: block; font-weight: 600; color: #444; margin-bottom: 8px; font-size: 0.95em; }
        .form-group input[type="text"], .form-group input[type="number"], .form-group textarea { width: 100%; padding: 12px 15px; border: 1px solid #ccc; border-radius: 8px; font-size: 1em; box-sizing: border-box; transition: all 0.3s; font-family: inherit; }
        .form-group input:focus, .form-group textarea:focus { border-color: #007bff; outline: none; box-shadow: 0 0 0 3px rgba(0,123,255,0.15); }
        .form-group textarea { height: 120px; resize: vertical; }

        /* Upload Immagine */
        .file-upload-box { border: 2px dashed #ccc; padding: 20px; border-radius: 8px; text-align: center; background: #f8f9fa; transition: border 0.3s; }
        .file-upload-box:hover { border-color: #007bff; }
        .current-image-preview { margin-bottom: 15px; text-align: left; background: white; padding: 15px; border-radius: 8px; border: 1px solid #eaeaea; display: inline-block; }
        .current-image-preview img { max-width: 150px; height: auto; border-radius: 4px; margin-top: 10px; }

        /* Checkbox Toggles */
        .checkbox-group { background: #f8fbff; border: 1px solid #b8daff; padding: 20px; border-radius: 8px; display: flex; gap: 30px; margin-bottom: 30px; }
        .form-group-checkbox { display: flex; align-items: center; gap: 10px; cursor: pointer; }
        .form-group-checkbox input[type="checkbox"] { transform: scale(1.3); cursor: pointer; }
        .form-group-checkbox label { margin: 0; cursor: pointer; font-weight: bold; color: #0056b3; }

        /* Bottoni */
        .btn-group { display: flex; gap: 15px; border-top: 2px solid #f0f0f0; padding-top: 25px; }
        .btn-action { display: inline-block; padding: 14px 25px; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s; text-decoration: none; text-align: center; flex: 1; }
        .btn-save { background: #28a745; }
        .btn-save:hover { background: #218838; }
        .btn-cancel { background: white; color: #6c757d; border: 2px solid #ced4da; }
        .btn-cancel:hover { background: #e9ecef; color: #495057; }

        @media (max-width: 600px) { .form-row { flex-direction: column; gap: 25px; } .checkbox-group { flex-direction: column; gap: 15px; } }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="admin-wrapper">
    <div class="admin-card">
        <h1>${empty prodotto ? 'Aggiungi Nuovo Prodotto' : 'Modifica Prodotto'}</h1>

        <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneProdotto" method="POST" enctype="multipart/form-data">

            <c:if test="${not empty prodotto}">
                <input type="hidden" name="id" value="${prodotto.id}">
            </c:if>

            <div class="form-row">
                <div class="form-group">
                    <label for="nome">Nome Prodotto</label>
                    <input type="text" id="nome" name="nome" value="${prodotto.nome}" placeholder="Es. Stratocaster" required>
                </div>
                <div class="form-group">
                    <label for="marca">Marca</label>
                    <input type="text" id="marca" name="marca" value="${prodotto.marca}" placeholder="Es. Fender" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="categoria">Categoria</label>
                    <input type="text" id="categoria" name="categoria" value="${prodotto.categoria}" placeholder="Es. Chitarre Elettriche" required>
                </div>
                <div class="form-group">
                    <label for="prezzo">Prezzo (€)</label>
                    <input type="number" id="prezzo" name="prezzo" value="${prodotto.prezzo}" step="0.01" placeholder="0.00" required>
                </div>
                <div class="form-group">
                    <label for="quantitaDisponibile">Quantità (Stock)</label>
                    <input type="number" id="quantitaDisponibile" name="quantitaDisponibile" value="${prodotto.quantitaDisponibile}" required>
                </div>
            </div>

            <div class="form-group">
                <label for="descrizione">Descrizione Dettagliata</label>
                <textarea id="descrizione" name="descrizione" placeholder="Scrivi una descrizione accattivante..." required>${prodotto.descrizione}</textarea>
            </div>

            <div class="form-group">
                <label for="immagine">Immagine Prodotto</label>
                <div class="file-upload-box">
                    <c:if test="${not empty prodotto.urlImmagine}">
                        <div class="current-image-preview">
                            <span style="font-size: 0.9em; font-weight: bold; color: #555;">Immagine attuale:</span><br>
                            <img src="${pageContext.request.contextPath}/${prodotto.urlImmagine}" alt="Immagine prodotto">
                        </div>
                        <p style="font-size: 0.9em; color: #666; margin-top: 15px;">Seleziona un nuovo file solo se vuoi sostituire l'immagine attuale.</p>
                    </c:if>
                    <input type="file" id="immagine" name="immagine" accept="image/png, image/jpeg, image/jpg" style="border: none; padding: 0;">
                </div>
            </div>

            <input type="hidden" name="urlImmagineEsistente" value="${prodotto.urlImmagine}">

            <div class="checkbox-group">
                <label class="form-group-checkbox">
                    <input type="checkbox" id="attivo" name="attivo" value="true" ${prodotto.attivo ? 'checked' : ''}>
                    <span>Prodotto Attivo (Visibile nel catalogo)</span>
                </label>
                <label class="form-group-checkbox">
                    <input type="checkbox" id="inVetrina" name="inVetrina" value="true" ${prodotto.inVetrina ? 'checked' : ''}>
                    <span>In Vetrina (Mostra in Homepage)</span>
                </label>
            </div>

            <div class="btn-group">
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.catalogo" class="btn-action btn-cancel">Annulla</a>
                <button type="submit" class="btn-action btn-save">💾 Salva Prodotto</button>
            </div>
        </form>
    </div>
</main>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>