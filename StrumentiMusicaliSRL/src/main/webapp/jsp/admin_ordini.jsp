<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E IMPORTAZIONE LIBRERIE JSTL
     ==================================================================== --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Gestione Ordini - Admin</title>

    <%-- Performance: Resource Hints per la risoluzione DNS e connessione TCP pre-emptive verso i font --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">

    <%-- Importazione del Design System Globale --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS (Stili Modulari per la Vista Logistica)
         ==================================================================== --%>
    <style>
        /* Container principale con costrizione di larghezza per favorire la leggibilità tabellare */
        .admin-wrapper { max-width: 1200px; margin: 40px auto; padding: 0 20px; min-height: calc(100vh - 250px); }
        .admin-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .admin-card h1 { margin-top: 0; color: #333; font-size: 2em; margin-bottom: 30px; border-bottom: 2px solid #f0f0f0; padding-bottom: 15px; }

        /* Data Grid Pattern (Gestione Tabellare) */
        .styled-table { width: 100%; border-collapse: collapse; margin-bottom: 30px; }
        .styled-table th, .styled-table td { padding: 15px; text-align: left; border-bottom: 1px solid #eaeaea; vertical-align: middle; }
        .styled-table th { background-color: #f8f9fa; color: #555; text-transform: uppercase; font-size: 0.85em; letter-spacing: 0.5px; border-top: 1px solid #eaeaea; }
        .styled-table tr:hover { background-color: #fdfdfd; } /* Affordance visiva (hover) */

        /* Evidenziazione cromatica per le chiavi primarie (ID) e i totali finanziari */
        .order-id { font-weight: bold; color: #007bff; }
        .order-total { font-weight: bold; color: #28a745; font-size: 1.1em; }

        /* Componenti interattivi (State Mutators) */
        .status-select { padding: 8px 12px; border-radius: 6px; border: 1px solid #ccc; font-weight: bold; color: #333; margin-right: 10px; cursor: pointer; }
        .btn-save-status { background: #007bff; color: white; border: none; padding: 8px 15px; border-radius: 6px; font-weight: bold; cursor: pointer; transition: background 0.3s; }
        .btn-save-status:hover { background: #0056b3; }
    </style>
</head>
<body>
<%-- Inclusione asincrona del componente Header --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="admin-wrapper">
    <div class="admin-card">
        <h1>Gestione Globale Ordini</h1>

        <%-- ====================================================================
             3. LOGICA DI CONTROLLO DEL FLUSSO (Empty State Pattern)
             ==================================================================== --%>
        <%-- L'uso di c:choose/c:when permette di gestire in modo elegante l'Empty State (stato vuoto).
             Mostrare una tabella vuota è considerata una cattiva pratica UX. --%>
        <c:choose>
            <c:when test="${empty listaOrdini}">
                <%-- Renderizza un messaggio esplicito se non ci sono record da mostrare --%>
                <div style="text-align: center; padding: 40px;">
                    <h2 style="color: #666;">Nessun ordine ricevuto finora.</h2>
                </div>
            </c:when>

            <%-- Se la lista contiene dati, procede al rendering della Data Grid --%>
            <c:otherwise>
                <table class="styled-table">
                    <thead>
                    <tr>
                        <th>ID Ordine</th>
                        <th>Data</th>
                        <th>Metodo Pagamento</th>
                        <th>Totale</th>
                        <th style="text-align: right;">Aggiorna Stato</th>
                    </tr>
                    </thead>
                    <tbody>
                        <%-- Iterazione sulla collezione di oggetti (Grafo 'Ordine') passata dal Controller --%>
                    <c:forEach items="${listaOrdini}" var="ordine">
                        <tr>
                                <%-- Data Binding via Expression Language (EL) --%>
                            <td class="order-id">#${ordine.id}</td>
                            <td>${ordine.data}</td>
                            <td>${ordine.metodoPagamento}</td>
                            <td class="order-total">${ordine.totale} €</td>
                            <td style="text-align: right;">

                                    <%-- ====================================================================
                                         4. GESTIONE DELLA MACCHINA A STATI (State Machine) VIA POST
                                         ==================================================================== --%>
                                    <%-- L'aggiornamento dello stato logistico (es. da "Spedito" a "Consegnato") è un'operazione
                                         idempotente ma mutabile sul DB. Pertanto, si utilizza un form con method="POST"
                                         per prevenire attacchi CSRF o caching errato da parte del browser. --%>
                                <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.gestioneOrdine" method="POST" style="margin: 0; display: inline-flex; align-items: center;">

                                        <%-- Passaggio trasparente della Primary Key (ID) per identificare il record target --%>
                                    <input type="hidden" name="idOrdine" value="${ordine.id}">

                                        <%-- ====================================================================
                                             5. DATA-DRIVEN SELECTION (Pre-popolamento dinamico della UI)
                                             ==================================================================== --%>
                                        <%-- Menu a tendina per la selezione del nuovo stato.
                                             Il tag <c:if> confronta il valore iterato (lo stato attuale) con l'opzione.
                                             Se coincidono, viene iniettato l'attributo 'selected', pre-compilando
                                             la tendina con lo stato corretto dell'ordine. --%>
                                    <select name="nuovoStato" class="status-select">
                                        <option value="In elaborazione" <c:if test="${ordine.stato == 'In elaborazione'}">selected</c:if>>⏳ In elaborazione</option>
                                        <option value="Spedito" <c:if test="${ordine.stato == 'Spedito'}">selected</c:if>>🚚 Spedito</option>
                                        <option value="Consegnato" <c:if test="${ordine.stato == 'Consegnato'}">selected</c:if>>✅ Consegnato</option>
                                        <option value="Annullato" <c:if test="${ordine.stato == 'Annullato'}">selected</c:if>>❌ Annullato</option>
                                    </select>

                                    <button type="submit" class="btn-save-status">Salva</button>
                                </form>

                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<%-- Inclusione del Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>