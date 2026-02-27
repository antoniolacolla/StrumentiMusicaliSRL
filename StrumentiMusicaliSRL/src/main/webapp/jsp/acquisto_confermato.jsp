<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E IMPORTAZIONE LIBRERIE
     ==================================================================== --%>
<%-- Importazione della Core Tag Library per la gestione dei flussi (c:if) --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Configurazione della codifica e attivazione della Expression Language (EL) --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Acquisto Confermato - Strumenti Musicali</title>
    <%-- DNS Prefetching e Preconnect per ottimizzare il caricamento dei font esterni (Performance) --%>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">

    <%-- Inclusione del foglio di stile globale tramite contextPath dinamico --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. CSS SCOPED (Stile specifico per la pagina di conferma)
         ==================================================================== --%>
    <style>
        /* Centratura verticale e orizzontale della card di conferma */
        .confirm-wrapper { display: flex; justify-content: center; align-items: center; min-height: calc(100vh - 200px); padding: 40px 20px; }

        /* Design della card basato sul pattern 'Shadow Box' per dare profondità */
        .confirm-card { background: white; padding: 50px 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.08); width: 100%; max-width: 650px; text-align: center; border: 1px solid #eaeaea; }

        /* Success Icon con enfasi visiva */
        .success-icon { font-size: 5em; margin-bottom: 10px; line-height: 1; }
        .confirm-card h1 { color: #28a745; margin-top: 0; font-size: 2.2em; margin-bottom: 10px; }
        .confirm-card p.subtitle { color: #555; font-size: 1.1em; margin-bottom: 30px; }

        /* Area tecnica: Riepilogo dati estratti dall'oggetto 'ordineConfermato' */
        .order-details-box { background-color: #f8fbff; border: 1px solid #b8daff; padding: 25px; border-radius: 8px; text-align: left; margin-bottom: 30px; }
        .order-details-box h3 { color: #0056b3; margin-top: 0; margin-bottom: 15px; font-size: 1.2em; border-bottom: 1px solid #cce5ff; padding-bottom: 10px; }
        .order-details-box p { margin: 8px 0; color: #333; font-size: 1.05em; }

        /* Enfasi sul totale economico */
        .total-amount { font-size: 1.4em; color: #28a745; font-weight: bold; margin-top: 15px; border-top: 1px solid #cce5ff; padding-top: 15px; }

        /* Box informativo contestuale (Pattern: Info/Alert Box) */
        .instruction-box { background-color: #f8f9fa; border: 1px solid #dee2e6; border-left: 5px solid #007bff; padding: 20px; border-radius: 6px; text-align: left; margin-bottom: 30px; font-size: 0.95em; color: #444; }
        .instruction-box h4 { margin-top: 0; color: #007bff; margin-bottom: 10px; }

        /* Stile dei pulsanti per le azioni post-acquisto */
        .btn-action { display: inline-block; padding: 12px 25px; border-radius: 8px; font-weight: bold; text-decoration: none; transition: all 0.3s; margin: 0 10px; }
        .btn-home { background-color: #007bff; color: white; }
        .btn-home:hover { background-color: #0056b3; }
        .btn-orders { background-color: white; color: #6c757d; border: 2px solid #ced4da; }
        .btn-orders:hover { background-color: #e9ecef; color: #495057; }
    </style>
</head>
<body>
<%-- Inclusione modulare del componente Header (Riuso del codice) --%>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="confirm-wrapper">
    <div class="confirm-card">
        <%-- Icona celebrativa e feedback immediato --%>
        <div class="success-icon">🎉</div>
        <h1>Ordine Confermato!</h1>

        <%-- Uso della Expression Language (EL) per recuperare il nome utente dalla Sessione --%>
        <p class="subtitle">Grazie per il tuo acquisto, ${sessionScope.utenteLoggato.nome}. Il tuo ordine è stato registrato con successo.</p>

        <div class="order-details-box">
            <%-- Estrazione dei dati dall'oggetto 'ordineConfermato' passato dal Controller nella Request --%>
            <h3>Dettagli Ordine #${ordineConfermato.id}</h3>
            <p><strong>Metodo di Pagamento:</strong> ${ordineConfermato.metodoPagamento}</p>
            <p><strong>Spedito a:</strong> ${ordineConfermato.indirizzo}, ${ordineConfermato.cap} ${ordineConfermato.citta}</p>
            <div class="total-amount">
                Totale Ordine: ${ordineConfermato.totale} €
            </div>
        </div>

        <%-- ====================================================================
             3. LOGICA CONDIZIONALE DI PRESENTAZIONE (JSTL c:if)
             ==================================================================== --%>

        <%-- BLOCCO A: Istruzioni specifiche per il pagamento offline (Bonifico) --%>
        <c:if test="${ordineConfermato.metodoPagamento == 'Bonifico Bancario'}">
            <div class="instruction-box">
                <h4>🏦 Istruzioni per il Bonifico</h4>
                <p>Ti preghiamo di effettuare il bonifico alle seguenti coordinate:</p>
                <p><strong>IBAN:</strong> IT00 A000 0000 0000 0000 0000 000</p>
                    <%-- Utilizzo dell'ID ordine come causale dinamica --%>
                <p><strong>Causale:</strong> Pagamento Ordine #${ordineConfermato.id}</p>
                <p><strong>Intestatario:</strong> Strumenti Musicali Srl</p>
                <p style="margin-top: 15px; font-size: 0.9em; color: #d32f2f;"><strong>⚠️ Attenzione:</strong> La spedizione partirà non appena i tempi bancari permetteranno di visualizzare l'accredito effettivo.</p>
            </div>
        </c:if>

        <%-- BLOCCO B: Istruzioni specifiche per il pagamento alla consegna --%>
        <c:if test="${ordineConfermato.metodoPagamento == 'Contrassegno'}">
            <%-- Cambio cromatico dinamico dello stile per attirare l'attenzione sull'avviso dei contanti --%>
            <div class="instruction-box" style="background-color: #fff8eb; border-color: #ffe8cc; border-left-color: #ff9900;">
                <h4 style="color: #e68a00;">📦 Pagamento alla Consegna</h4>
                <p>Il tuo ordine verrà elaborato immediatamente.</p>
                <p>Ricorda di preparare la somma in contanti. <strong>Il totale da pagare al corriere sarà l'importo dell'ordine più 2,00 € di commissione</strong>.</p>
            </div>
        </c:if>

        <%-- ====================================================================
             4. NAVIGAZIONE POST-PROCESSO
             ==================================================================== --%>
        <div style="margin-top: 30px;">
            <%-- Redirect al Dispatcher per tornare alla vista catalogo o allo storico ordini --%>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=HomeManagement.view" class="btn-action btn-home">Torna alla Vetrina</a>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.storicoOrdini" class="btn-action btn-orders">I Miei Ordini</a>
        </div>
    </div>
</main>

<%-- Inclusione del Footer --%>
<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>