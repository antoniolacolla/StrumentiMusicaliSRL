<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E IMPORTAZIONE LIBRERIE
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Gestione Utenti - Admin</title>

    <%-- Ottimizzazione caricamento Web Fonts --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">

    <%-- Foglio di stile globale --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS (Design System per il Back-Office)
         ==================================================================== --%>
    <style>
        /* Layout Strutturale: Max-Width per coerenza visiva con le altre pagine admin */
        .admin-wrapper { max-width: 1200px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .admin-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .admin-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        /* Data Grid (Tabella Dati) */
        .styled-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; }
        .styled-table th, .styled-table td { padding: 15px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; text-transform: uppercase; font-size: 0.85em; letter-spacing: 0.5px; border-top: 1px solid #eaeaea; }

        /* Micro-interazione UX: riga evidenziata all'hover */
        .styled-table tr:hover { background-color: #fdfdfd; }

        /* Componente UI 'Badge' per i metadati utente */
        .badge { padding: 5px 10px; border-radius: 50px; font-size: 0.8em; font-weight: bold; text-transform: uppercase; display: inline-block; }
        /* Varianti cromatiche semantiche per i Badge */
        .badge-admin { background-color: #cce5ff; color: #004085; }      /* Blu: Sicurezza/Potere */
        .badge-cliente { background-color: #e2e3e5; color: #383d41; }    /* Grigio: Neutro */
        .badge-blocked { background-color: #f8d7da; color: #721c24; }    /* Rosso: Pericolo/Bloccato */
        .badge-active { background-color: #d4edda; color: #155724; }     /* Verde: Sicuro/Attivo */

        /* Pulsanti di Azione CRUD (State Mutators) */
        .btn-admin { padding: 8px 12px; border: none; border-radius: 6px; font-weight: bold; cursor: pointer; transition: all 0.2s; font-size: 0.85em; margin-right: 5px; }
        .btn-blue { background-color: #007bff; color: white; }
        .btn-blue:hover { background-color: #0056b3; }
        .btn-gray { background-color: #6c757d; color: white; }
        .btn-gray:hover { background-color: #5a6268; }
        .btn-red { background-color: #dc3545; color: white; }
        .btn-red:hover { background-color: #c82333; }
        .btn-green { background-color: #28a745; color: white; }
        .btn-green:hover { background-color: #218838; }
    </style>
</head>
<body>
<%-- Inclusione Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="admin-wrapper">
    <div class="admin-card">
        <h1>Gestione Utenti Registrati</h1>

        <%-- ====================================================================
             3. DATA GRID DEGLI UTENTI
             ==================================================================== --%>
        <table class="styled-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Nome</th>
                <th>Email</th>
                <th>Ruolo</th>
                <th>Stato</th>
                <th style="text-align: right;">Azioni</th>
            </tr>
            </thead>
            <tbody>
            <%-- Iterazione sul dataset fornito dal Controller AdminManagement --%>
            <c:forEach items="${listaUtenti}" var="utente">
                <tr>
                    <td style="font-weight: bold; color: #888;">#${utente.id}</td>
                    <td style="font-weight: bold; color: #333;">${utente.nome} ${utente.cognome}</td>
                    <td>${utente.email}</td>

                        <%-- BADGE DINAMICI: Il colore del badge cambia in base al ruolo dell'utente --%>
                    <td>
                        <span class="badge ${utente.ruolo == 'admin' ? 'badge-admin' : 'badge-cliente'}">${utente.ruolo}</span>
                    </td>

                        <%-- BADGE DINAMICI: Il colore del badge cambia in base allo stato di blocco --%>
                    <td>
                        <span class="badge ${utente.bloccato ? 'badge-blocked' : 'badge-active'}">${utente.bloccato ? 'Bloccato' : 'Attivo'}</span>
                    </td>

                    <td style="text-align: right;">
                            <%-- ====================================================================
                                 4. PROTEZIONE CONTRO AZIONI AUTO-DISTRUTTIVE (Self-Harm Prevention)
                                 ==================================================================== --%>
                            <%-- REGOLA DI BUSINESS: Un amministratore NON può bloccare, declassare
                                 o modificare se stesso. Questo blocco <c:if> confronta l'ID della riga
                                 corrente con l'ID salvato nella sessione. Se combaciano, nasconde i bottoni.--%>
                        <c:if test="${utente.id != sessionScope.utenteLoggato.id}">
                            <div style="display: flex; justify-content: flex-end; gap: 5px;">

                                    <%-- ====================================================================
                                         5. STATE MUTATION TRAMITE POST FORM (Sicurezza)
                                         ==================================================================== --%>
                                    <%-- NOTA: Invece di usare un semplice link (<a href="...">),
                                         qui si utilizzano Form HTML con metodo POST.
                                         Questo è fondamentale perché azioni che mutano lo stato del database
                                         (come il blocco di un utente) non dovrebbero MAI essere eseguite
                                         tramite richieste GET (le quali sono memorizzate nella cache,
                                         nella cronologia e sono vulnerabili ad attacchi CSRF). --%>

                                    <%-- FORM 1: Gestione Blocco / Sblocco (Banning) --%>
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneUtente" method="POST" style="margin: 0;">
                                        <%-- Passaggio dati invisibile all'utente --%>
                                    <input type="hidden" name="utenteId" value="${utente.id}">

                                    <c:if test="${utente.bloccato}">
                                        <input type="hidden" name="action" value="sblocca">
                                        <button type="submit" class="btn-admin btn-green">Sblocca</button>
                                    </c:if>
                                    <c:if test="${!utente.bloccato}">
                                        <input type="hidden" name="action" value="blocca">
                                        <button type="submit" class="btn-admin btn-red">Blocca</button>
                                    </c:if>
                                </form>

                                    <%-- FORM 2: Gestione Ruoli (Privilege Escalation / De-escalation) --%>
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneUtente" method="POST" style="margin: 0;">
                                    <input type="hidden" name="utenteId" value="${utente.id}">

                                    <c:if test="${utente.ruolo == 'cliente'}">
                                        <input type="hidden" name="action" value="promuovi">
                                        <button type="submit" class="btn-admin btn-blue">Promuovi Admin</button>
                                    </c:if>
                                    <c:if test="${utente.ruolo == 'admin'}">
                                        <input type="hidden" name="action" value="demuovi">
                                        <button type="submit" class="btn-admin btn-gray">Rimuovi Admin</button>
                                    </c:if>
                                </form>

                            </div>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</main>

<%-- Inclusione Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>