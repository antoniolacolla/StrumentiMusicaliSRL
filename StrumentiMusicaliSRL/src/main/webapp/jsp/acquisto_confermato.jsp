<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html>
<head>
    <title>Acquisto Confermato - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <style>
        body { background-color: #f8f9fa; }
        .confirm-wrapper { display: flex; justify-content: center; align-items: center; min-height: calc(100vh - 200px); padding: 40px 20px; }

        .confirm-card { background: white; padding: 50px 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.08); width: 100%; max-width: 650px; text-align: center; border: 1px solid #eaeaea; }

        .success-icon { font-size: 5em; margin-bottom: 10px; line-height: 1; }
        .confirm-card h1 { margin-top: 0; color: #28a745; font-size: 2.5em; margin-bottom: 10px; }
        .order-number { font-size: 1.3em; font-weight: bold; color: #333; margin-bottom: 30px; background: #f8f9fa; display: inline-block; padding: 10px 20px; border-radius: 8px; border: 1px dashed #ccc; }

        /* Box Istruzioni Pagamento */
        .instruction-box { background-color: #f8fbff; border: 1px solid #b8daff; border-radius: 8px; padding: 25px; text-align: left; margin-bottom: 30px; }
        .instruction-box h4 { color: #0056b3; margin-top: 0; margin-bottom: 15px; font-size: 1.2em; border-bottom: 1px solid #cce5ff; padding-bottom: 10px; }
        .instruction-box p { margin: 8px 0; color: #444; font-size: 1.05em; }
        .iban-highlight { font-family: monospace; font-size: 1.2em; background: #fff; padding: 5px 10px; border: 1px solid #ccc; border-radius: 4px; display: inline-block; letter-spacing: 1px; }

        /* Bottoni */
        .btn-action { display: inline-block; padding: 14px 25px; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s; text-decoration: none; }
        .btn-home { background: #007bff; }
        .btn-home:hover { background: #0056b3; }
        .btn-orders { background: white; color: #007bff; border: 2px solid #007bff; margin-left: 10px; }
        .btn-orders:hover { background: #f0f8ff; }

        @media (max-width: 480px) {
            .btn-action { display: block; width: 100%; margin: 10px 0 0 0; }
        }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="confirm-wrapper">
    <div class="confirm-card">
        <div class="success-icon">✅</div>
        <h1>Grazie per il tuo ordine!</h1>
        <p style="font-size: 1.1em; color: #666; margin-bottom: 20px;">Abbiamo ricevuto la tua richiesta e stiamo preparando i tuoi strumenti.</p>

        <div class="order-number">
            Numero Ordine: #${ordineConfermato.id}
        </div>

        <c:if test="${ordineConfermato.metodoPagamento == 'Bonifico Bancario'}">
            <div class="instruction-box">
                <h4>🏦 Istruzioni per il Bonifico Bancario</h4>
                <p>Per completare l'ordine, effettua un bonifico utilizzando i seguenti dati:</p>
                <p style="margin-top: 15px;"><strong>IBAN:</strong> <br><span class="iban-highlight">IT60 X054 2811 1010 0000 0123 456</span></p>
                <p><strong>Causale:</strong> Pagamento Ordine #${ordineConfermato.id}</p>
                <p><strong>Intestatario:</strong> Strumenti Musicali Srl</p>
                <p style="margin-top: 15px; font-size: 0.9em; color: #d32f2f;"><strong>⚠️ Attenzione:</strong> La spedizione partirà non appena i tempi bancari permetteranno di visualizzare l'accredito effettivo sul nostro conto (solitamente 1-2 giorni lavorativi). Per velocizzare la pratica, puoi inviarci la contabile via email.</p>
            </div>
        </c:if>

        <c:if test="${ordineConfermato.metodoPagamento == 'Contrassegno'}">
            <div class="instruction-box" style="background-color: #fff8eb; border-color: #ffe8cc;">
                <h4 style="color: #e68a00; border-color: #ffe8cc;">📦 Pagamento alla Consegna</h4>
                <p>Il tuo ordine verrà elaborato immediatamente.</p>
                <p>Ricorda di preparare la somma in contanti al momento della consegna da parte del corriere (include la commissione di 2,00 €). Il corriere non è tenuto a dare il resto.</p>
            </div>
        </c:if>

        <div style="margin-top: 30px;">
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=HomeManagement.view" class="btn-action btn-home">Torna alla Vetrina</a>
            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.storicoOrdini" class="btn-action btn-orders">Vedi i tuoi Ordini</a>
        </div>
    </div>
</main>

<jsp:include page="/jsp/partials/footer.jsp"/>
</body>
</html>