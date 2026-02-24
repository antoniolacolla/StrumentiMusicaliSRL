<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Gestione Catalogo - Admin</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        body { background-color: #f8f9fa; }
        .admin-wrapper { max-width: 1200px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .admin-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        .header-flex { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; margin-bottom: 25px; }
        .header-flex h1 { margin: 0; color: #333; font-size: 2em; }

        .btn-add { background: #28a745; color: white; padding: 12px 24px; text-decoration: none; border-radius: 8px; font-weight: bold; font-size: 1.1em; transition: background 0.2s; }
        .btn-add:hover { background: #218838; }

        .styled-table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        .styled-table th, .styled-table td { padding: 16px; text-align: left; border-bottom: 1px solid #eaeaea; }
        .styled-table th { background-color: #f8f9fa; color: #555; font-weight: 600; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; }

        .badge { padding: 4px 8px; border-radius: 4px; font-size: 0.85em; font-weight: bold; }
        .badge-si { background: #d4edda; color: #155724; }
        .badge-no { background: #f8d7da; color: #721c24; }

        .btn-edit { background: #007bff; color: white; padding: 8px 16px; text-decoration: none; border-radius: 6px; font-weight: bold; font-size: 0.9em; transition: background 0.2s; }
        .btn-edit:hover { background: #0056b3; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>
<main class="admin-wrapper">
    <div class="admin-card">
        <div class="header-flex">
            <h1>Inventario e Catalogo</h1>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.viewGestioneProdotto" class="btn-add">+ Nuovo Prodotto</a>
        </div>

        <table class="styled-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Prodotto</th>
                <th>Prezzo</th>
                <th style="text-align: center;">Stock</th>
                <th style="text-align: center;">Attivo</th>
                <th style="text-align: center;">In Vetrina</th>
                <th style="text-align: right;">Azioni</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${listaProdotti}" var="prodotto">
                <tr>
                    <td style="font-weight: bold; color: #888;">#${prodotto.id}</td>
                    <td>
                        <div style="font-weight: bold; color: #333;">${prodotto.nome}</div>
                        <div style="font-size: 0.85em; color: #666;">${prodotto.marca}</div>
                    </td>
                    <td style="font-weight: bold; color: #28a745;">${prodotto.prezzo} €</td>
                    <td style="text-align: center; font-weight: bold; ${prodotto.quantitaDisponibile == 0 ? 'color: #dc3545;' : ''}">${prodotto.quantitaDisponibile}</td>
                    <td style="text-align: center;">
                        <span class="badge ${prodotto.attivo ? 'badge-si' : 'badge-no'}">${prodotto.attivo ? 'Sì' : 'No'}</span>
                    </td>
                    <td style="text-align: center;">
                        <span class="badge ${prodotto.inVetrina ? 'badge-si' : 'badge-no'}">${prodotto.inVetrina ? 'Sì' : 'No'}</span>
                    </td>
                    <td style="text-align: right;">
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.viewGestioneProdotto&id=${prodotto.id}" class="btn-edit">✎ Modifica</a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</main>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>