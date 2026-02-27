<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E LIBRERIE
     ==================================================================== --%>
<%-- Importazione della JSTL Core per il costrutto iterativo <c:forEach> --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Configurazione UTF-8 e attivazione della Expression Language (EL) --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Gestione Catalogo - Admin</title>

    <%-- Ottimizzazione del rendering dei font (Resource Hints) --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">

    <%-- Foglio di stile globale del framework --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS (Stili specifici per l'interfaccia Back-Office)
         ==================================================================== --%>
    <style>
        /* Layout a larghezza contenuta (Max-Width) per favorire la leggibilità dei dati tabellari */
        .admin-wrapper { max-width: 1200px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }

        /* Pattern 'Card' per isolare visivamente la tabella dallo sfondo neutro */
        .admin-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }

        /* Flexbox per allineare il titolo a sinistra e il bottone "Aggiungi" a destra */
        .header-flex { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; margin-bottom: 25px; }
        .header-flex h1 { margin: 0; color: #333; font-size: 2em; }

        /* Stile Primary Action (Call to Action) per l'aggiunta di un nuovo record */
        .btn-add { background-color: #28a745; color: white; padding: 12px 24px; border-radius: 8px; text-decoration: none; font-weight: bold; transition: all 0.3s; }
        .btn-add:hover { background-color: #218838; transform: translateY(-2px); }

        /* Design System della Data Grid (Tabella) */
        .styled-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; }
        .styled-table th, .styled-table td { padding: 15px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; text-transform: uppercase; font-size: 0.85em; letter-spacing: 0.5px; border-top: 1px solid #eaeaea; }

        /* Micro-interazione: evidenzia l'intera riga al passaggio del mouse (UX pattern) */
        .styled-table tr:hover { background-color: #fdfdfd; }

        /* UI Pattern: Badge di stato (Feedback visivo immediato) */
        .badge { padding: 5px 10px; border-radius: 50px; font-size: 0.8em; font-weight: bold; text-transform: uppercase; display: inline-block; }
        .badge-si { background-color: #d4edda; color: #155724; } /* Verde per esiti positivi */
        .badge-no { background-color: #f8d7da; color: #721c24; } /* Rosso per esiti negativi */

        /* Bottone per le operazioni CRUD (Update) */
        .btn-edit { background: #007bff; color: white; padding: 8px 16px; border-radius: 6px; text-decoration: none; font-weight: bold; transition: background 0.2s; font-size: 0.9em; }
        .btn-edit:hover { background: #0056b3; }
    </style>
</head>
<body>
<%-- Inclusione modulare dell'header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="admin-wrapper">
    <div class="admin-card">

        <%-- Header della card con la Primary Action --%>
        <div class="header-flex">
            <h1>Gestione Catalogo Prodotti</h1>
            <%-- Routing verso la vista di inserimento vuota (senza ID) --%>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.viewGestioneProdotto" class="btn-add">➕ Aggiungi Prodotto</a>
        </div>

        <%-- ====================================================================
             3. DATA GRID (Tabella Dati)
             ==================================================================== --%>
        <table class="styled-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Prodotto</th>
                <th>Prezzo</th>
                <th style="text-align: center;">Scorte</th>
                <th style="text-align: center;">Attivo</th>
                <th style="text-align: center;">In Vetrina</th>
                <th style="text-align: right;">Azioni</th>
            </tr>
            </thead>
            <tbody>
            <%-- ====================================================================
                 4. ITERAZIONE E DATA BINDING JSTL
                 ==================================================================== --%>
            <%-- Il tag <c:forEach> itera sull'attributo 'listaProdotti' istanziato nel Controller
                 e crea una riga <tr> per ogni oggetto 'Strumento' trovato nel database. --%>
            <c:forEach items="${listaProdotti}" var="prodotto">
                <tr>
                        <%-- Dati anagrafici base --%>
                    <td style="font-weight: bold; color: #888;">#${prodotto.id}</td>
                    <td>
                        <div style="font-weight: bold; color: #333;">${prodotto.nome}</div>
                        <div style="font-size: 0.85em; color: #666;">${prodotto.marca}</div>
                    </td>
                    <td style="font-weight: bold; color: #28a745;">${prodotto.prezzo} €</td>

                        <%-- DATA-DRIVEN STYLING (Stile guidato dai dati)
                             Operatore ternario nella Expression Language: se le scorte sono a 0 (Out of Stock),
                             viene iniettato inline il colore rosso (#dc3545) per allertare l'admin. --%>
                    <td style="text-align: center; font-weight: bold; ${prodotto.quantitaDisponibile == 0 ? 'color: #dc3545;' : ''}">
                            ${prodotto.quantitaDisponibile}
                    </td>

                        <%-- BADGE DINAMICI
                             Si applica l'operatore ternario per decidere sia quale classe CSS assegnare
                             ('badge-si' vs 'badge-no'), sia quale stringa testuale mostrare ('Sì' vs 'No')
                             basandosi sui boolean 'attivo' e 'inVetrina'. --%>
                    <td style="text-align: center;">
                        <span class="badge ${prodotto.attivo ? 'badge-si' : 'badge-no'}">${prodotto.attivo ? 'Sì' : 'No'}</span>
                    </td>
                    <td style="text-align: center;">
                        <span class="badge ${prodotto.inVetrina ? 'badge-si' : 'badge-no'}">${prodotto.inVetrina ? 'Sì' : 'No'}</span>
                    </td>

                        <%-- AZIONE DI MODIFICA (Update)
                             Inietta dinamicamente l'ID del prodotto nella querystring (&id=${prodotto.id}).
                             Questo parametro verrà intercettato dal metodo 'viewGestioneProdotto' del Controller
                             per pre-compilare il form con i dati esistenti. --%>
                    <td style="text-align: right;">
                        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.viewGestioneProdotto&id=${prodotto.id}" class="btn-edit">✎ Modifica</a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</main>

<%-- Inclusione del footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>