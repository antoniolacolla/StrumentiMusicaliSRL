<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <title>Checkout - Strumenti Musicali</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <%-- ====================================================================
         2. SCOPED CSS E DESIGN DEL WIZARD (UI Pattern)
         ==================================================================== --%>
    <style>
        .checkout-wrapper { max-width: 800px; margin: 40px auto; padding: 0 20px; }
        .checkout-card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.05); border: 1px solid #eaeaea; }
        .checkout-card h1 { margin-top: 0; color: #333; font-size: 2em; text-align: center; margin-bottom: 30px; }
        .checkout-card h2 { color: #444; font-size: 1.4em; margin-bottom: 20px; border-bottom: 2px solid #f0f0f0; padding-bottom: 10px; }

        /* ====================================================================
           PROGRESS BAR: Fornisce feedback visivo e orientamento (Wayfinding)
           ==================================================================== */
        .progress-bar { display: flex; justify-content: space-between; margin-bottom: 40px; position: relative; }
        /* Pseudo-elemento ::before per creare la linea di collegamento grigia tra gli step */
        .progress-bar::before { content: ''; position: absolute; top: 15px; left: 0; right: 0; height: 3px; background: #e9ecef; z-index: 1; }

        .step-indicator { position: relative; z-index: 2; background: #ffffff; padding: 0 10px; text-align: center; color: #adb5bd; font-weight: bold; width: 33%; }
        .step-indicator .circle { display: inline-flex; justify-content: center; align-items: center; width: 34px; height: 34px; border-radius: 50%; background: #e9ecef; color: #6c757d; margin-bottom: 8px; font-size: 1.1em; transition: all 0.3s; }

        /* Modificatori di stato per la Progress Bar gestiti dinamicamente da JSTL */
        .step-indicator.active { color: #007bff; }
        .step-indicator.active .circle { background: #007bff; color: white; box-shadow: 0 0 0 4px rgba(0,123,255,0.2); }
        .step-indicator.completed .circle { background: #28a745; color: white; }

        /* Base Form Styling */
        .form-group { margin-bottom: 20px; }
        .form-group label { display: block; font-weight: 600; color: #444; margin-bottom: 8px; font-size: 0.95em; }
        .form-group input { width: 100%; padding: 12px 15px; border: 1px solid #ccc; border-radius: 8px; font-size: 1em; box-sizing: border-box; transition: all 0.3s; }
        .form-group input:focus { border-color: #007bff; outline: none; box-shadow: 0 0 0 3px rgba(0,123,255,0.15); }

        /* UI Pattern: Selectable Cards per i metodi di pagamento (UX ottimizzata per Touch) */
        .payment-option { display: flex; align-items: flex-start; padding: 15px 20px; border: 2px solid #e9ecef; border-radius: 8px; margin-bottom: 15px; cursor: pointer; transition: all 0.2s; background: #fff; }
        .payment-option:hover { border-color: #b8daff; background: #f8fbff; }
        .payment-option input[type="radio"] { margin-top: 4px; margin-right: 15px; transform: scale(1.2); cursor: pointer; }
        .payment-option .pay-title { font-weight: bold; font-size: 1.1em; color: #333; display: block; }
        .payment-option .pay-desc { font-size: 0.9em; color: #666; margin-top: 5px; }

        /* Contenitore a scomparsa per i campi condizionali (es. Carta di Credito) */
        .payment-details { display: none; padding: 25px 20px; background-color: #f8fbff; border: 1px solid #b8daff; border-radius: 8px; margin-top: -5px; margin-bottom: 20px; font-size: 0.95em; color: #444; }
        .cc-row { display: flex; gap: 15px; margin-bottom: 15px; }
        .cc-row .form-group { flex: 1; margin-bottom: 0; }
        @media (max-width: 500px) { .cc-row { flex-direction: column; gap: 15px; } }

        /* Box Riepilogo Ordine (Step 3) */
        .summary-box { background-color: #f8f9fa; padding: 25px; border-radius: 8px; border: 1px solid #e9ecef; margin-bottom: 25px; }
        .summary-box p { margin: 10px 0; font-size: 1.05em; color: #555; }
        .summary-box .total-row { display: flex; justify-content: space-between; align-items: center; font-size: 1.4em; border-top: 2px solid #dee2e6; padding-top: 15px; margin-top: 15px; font-weight: bold; color: #28a745; }

        /* Bottoni Avanti/Indietro */
        .btn-action { display: inline-block; width: 100%; padding: 14px; color: white; border: none; border-radius: 8px; font-size: 1.1em; font-weight: bold; cursor: pointer; transition: background 0.3s; text-align: center; text-decoration: none; box-sizing: border-box; }
        .btn-primary { background: #007bff; }
        .btn-primary:hover { background: #0056b3; }
        .btn-success { background: #ff9900; color: white; font-size: 1.2em; }
        .btn-success:hover { background: #e68a00; }
        .btn-outline { background: transparent; color: #6c757d; border: 2px solid #ced4da; margin-top: 15px; }
        .btn-outline:hover { background: #e9ecef; color: #495057; }
        .btn-group { display: flex; gap: 15px; margin-top: 25px; }
        .btn-group .btn-action { flex: 1; }
    </style>
</head>
<body>
<jsp:include page="/jsp/partials/header.jsp"/>

<main class="checkout-wrapper">
    <div class="checkout-card">
        <h1>Concludi il tuo Ordine</h1>

        <%-- ====================================================================
             3. DATA-DRIVEN PROGRESS BAR
             ==================================================================== --%>
        <%-- La variabile ${step} passata dal Controller determina dinamicamente
             quale fase evidenziare, assegnando le classi 'active' o 'completed'. --%>
        <div class="progress-bar">
            <div class="step-indicator ${step == 'address' || empty step ? 'active' : 'completed'}">
                <div class="circle">1</div><div>Spedizione</div>
            </div>
            <div class="step-indicator ${step == 'payment' ? 'active' : (step == 'confirm' ? 'completed' : '')}">
                <div class="circle">2</div><div>Pagamento</div>
            </div>
            <div class="step-indicator ${step == 'confirm' ? 'active' : ''}">
                <div class="circle">3</div><div>Conferma</div>
            </div>
        </div>

        <%-- ====================================================================
             4. FASE 1: INDIRIZZO (State Management via Session)
             ==================================================================== --%>
        <c:if test="${step == 'address' || empty step}">
            <h2>Indirizzo di Spedizione</h2>
            <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.viewCheckout" method="POST">
                    <%-- Hidden input vitale: informa il Controller a quale step stiamo transitando --%>
                <input type="hidden" name="step" value="address">

                    <%-- Pre-popolamento dinamico: Se l'utente clicca "Indietro" dallo Step 2,
                         i valori vengono re-idratati dalla Sessione (sessionScope.destinatario)
                         per evitare che debba riscrivere tutto (UX Best Practice). --%>
                <div class="form-group">
                    <label for="destinatario">Nominativo Destinatario (o Presso)</label>
                    <input type="text" id="destinatario" name="destinatario" value="${sessionScope.destinatario}" placeholder="es. Mario Rossi c/o Portineria" required>
                </div>

                <div class="form-group">
                    <label for="indirizzo">Indirizzo Completo (Via e civico)</label>
                    <input type="text" id="indirizzo" name="indirizzo" value="${sessionScope.indirizzo}" placeholder="es. Via Roma 12" required>
                </div>

                <div style="display: flex; gap: 20px;">
                    <div class="form-group" style="flex: 2;">
                        <label for="citta">Città</label>
                        <input type="text" id="citta" name="citta" value="${sessionScope.citta}" placeholder="es. Milano" required>
                    </div>
                    <div class="form-group" style="flex: 1;">
                        <label for="cap">CAP</label>
                        <input type="text" id="cap" name="cap" value="${sessionScope.cap}" placeholder="es. 20100" required>
                    </div>
                </div>

                <button type="submit" class="btn-action btn-primary" style="margin-top: 10px;">Vai al Metodo di Pagamento →</button>
            </form>
        </c:if>

        <%-- ====================================================================
             5. FASE 2: PAGAMENTO E RILEVAMENTO JS EVENT-DRIVEN
             ==================================================================== --%>
        <c:if test="${step == 'payment'}">
            <h2>Scegli come pagare</h2>
            <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.viewCheckout" method="POST">
                <input type="hidden" name="step" value="payment">

                    <%-- Opzione 1: Carta di Credito (Campo sensibile, non persistito per sicurezza) --%>
                <label class="payment-option">
                    <input type="radio" name="metodoPagamento" value="Carta di Credito" required id="radioCarta">
                    <div>
                        <span class="pay-title">💳 Carta di Credito / Debito</span>
                        <span class="pay-desc">Paga in modo sicuro con la tua carta (Visa, Mastercard, Maestro).</span>
                    </div>
                </label>

                    <%-- Modulo a scomparsa gestito via JavaScript.
                         NOTA: Per scopi didattici il form carta è finto, ma simula il comportamento
                         di un gateway reale come Stripe o PayPal. --%>
                <div id="dettagliCarta" class="payment-details">
                    <div class="cc-row">
                        <div class="form-group">
                            <label for="ccNome">Nome Intestatario</label>
                            <input type="text" id="ccNome" name="ccNome" placeholder="Mario" class="cc-input">
                        </div>
                        <div class="form-group">
                            <label for="ccCognome">Cognome Intestatario</label>
                            <input type="text" id="ccCognome" name="ccCognome" placeholder="Rossi" class="cc-input">
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="ccNumero">Numero di Carta</label>
                        <input type="text" id="ccNumero" name="ccNumero" placeholder="0000 0000 0000 0000" maxlength="19" class="cc-input">
                    </div>
                    <div class="cc-row">
                        <div class="form-group">
                            <label for="ccScadenza">Scadenza (MM/AA)</label>
                            <input type="text" id="ccScadenza" name="ccScadenza" placeholder="12/25" maxlength="5" class="cc-input">
                        </div>
                        <div class="form-group">
                            <label for="ccCvv">CVV</label>
                            <input type="password" id="ccCvv" name="ccCvv" placeholder="123" maxlength="4" class="cc-input">
                        </div>
                    </div>
                </div>

                <label class="payment-option">
                    <input type="radio" name="metodoPagamento" value="Contrassegno" id="radioContrassegno">
                    <div>
                        <span class="pay-title">📦 Pagamento alla Consegna (Contrassegno)</span>
                        <span class="pay-desc">Paga in contanti alla consegna. Il corriere ti chiederà <strong style="color: #d32f2f;">2,00 € aggiuntivi</strong>.</span>
                    </div>
                </label>
                <div id="dettagliContrassegno" class="payment-details">
                    <p>Prepara l'importo esatto in contanti (inclusi i 2,00 € di commissione) al momento della consegna.</p>
                </div>

                <label class="payment-option">
                    <input type="radio" name="metodoPagamento" value="Bonifico Bancario" id="radioBonifico">
                    <div>
                        <span class="pay-title">🏦 Bonifico Bancario Anticipato</span>
                        <span class="pay-desc">Riceverai le coordinate IBAN al termine dell'ordine.</span>
                    </div>
                </label>
                <div id="dettagliBonifico" class="payment-details">
                    <p>⚠️ <strong>Attenzione:</strong> L'ordine verrà spedito solo dopo l'effettivo accredito.</p>
                </div>

                <div class="btn-group">
                        <%-- Ritorno allo step 1 senza validazione --%>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.viewCheckout&step=address" class="btn-action btn-outline">← Indietro</a>
                    <button type="submit" class="btn-action btn-primary" style="flex: 2;">Rivedi Ordine →</button>
                </div>
            </form>
        </c:if>

        <%-- ====================================================================
             6. FASE 3: CONFERMA E TRANSAZIONE FINALE
             ==================================================================== --%>
        <c:if test="${step == 'confirm'}">
            <h2>Riepilogo Ordine</h2>
            <div class="summary-box">
                    <%-- EL Expression Avanzata: Operatore Ternario combinato con la funzione String.concat() --%>
                <p><strong>👤 Destinatario:</strong> ${not empty sessionScope.destinatario ? sessionScope.destinatario : sessionScope.utenteLoggato.nome.concat(' ').concat(sessionScope.utenteLoggato.cognome)}</p>
                <p><strong>📍 Spedizione a:</strong> ${sessionScope.indirizzo}, ${sessionScope.cap} ${sessionScope.citta}</p>
                <p><strong>💳 Metodo di Pagamento:</strong> ${sessionScope.metodoPagamento}</p>

                <c:if test="${sessionScope.metodoPagamento == 'Contrassegno'}">
                    <p style="color: #d32f2f; margin-top: 15px;"><em>Nota: Al momento della consegna, il corriere richiederà un supplemento di 2,00 €.</em></p>
                </c:if>

                <div class="total-row">
                    <span>Totale prodotti:</span>
                    <span>${sessionScope.carrello.totale} €</span>
                </div>
            </div>

            <%-- Questo è l'unico vero endpoint che scatenerà la scrittura sul Database Relazionale (INSERT) --%>
            <form action="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.confermaOrdine" method="POST">
                <button type="submit" class="btn-action btn-success">✅ Conferma e Acquista Ora</button>
            </form>

            <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.viewCheckout&step=payment" class="btn-action btn-outline">← Torna ai Metodi di Pagamento</a>
        </c:if>
    </div>
</main>

<jsp:include page="/jsp/partials/footer.jsp"/>

<%-- ====================================================================
     7. JAVASCRIPT: MANIPOLAZIONE DINAMICA DEL DOM E VALIDAZIONE CLIENT-SIDE
     ==================================================================== --%>
<script>
    /* Inizializzazione sicura: esegue il codice solo quando il DOM è completamente caricato */
    document.addEventListener('DOMContentLoaded', function() {
        const paymentRadios = document.querySelectorAll('input[name="metodoPagamento"]');

        // Mappatura tra i radio button e i div informativi a scomparsa
        const detailsDivs = {
            'radioCarta': document.getElementById('dettagliCarta'),
            'radioContrassegno': document.getElementById('dettagliContrassegno'),
            'radioBonifico': document.getElementById('dettagliBonifico')
        };
        const ccInputs = document.querySelectorAll('.cc-input');

        /* Funzione Core per l'aggiornamento reattivo dell'interfaccia */
        function updateDetails() {
            // Reset globale: nasconde tutti i dettagli e disabilita la validazione obbligatoria
            document.querySelectorAll('.payment-details').forEach(div => div.style.display = 'none');
            ccInputs.forEach(input => input.required = false);

            // Trova il radio button attualmente selezionato
            const selectedRadio = document.querySelector('input[name="metodoPagamento"]:checked');

            // Se esiste, mostra il suo div specifico
            if (selectedRadio && detailsDivs[selectedRadio.id]) {
                detailsDivs[selectedRadio.id].style.display = 'block';

                // VALIDAZIONE CONDIZIONALE: Se l'utente seleziona "Carta", attiva dinamicamente
                // l'attributo HTML5 'required' sui campi del numero e CVV. Altrimenti lo ignora.
                if(selectedRadio.id === 'radioCarta') {
                    ccInputs.forEach(input => input.required = true);
                }
            }

            // Evidenziazione cromatica del box genitore (UX Feedback)
            document.querySelectorAll('.payment-option').forEach(opt => opt.style.borderColor = '#e9ecef');
            if(selectedRadio) {
                selectedRadio.closest('.payment-option').style.borderColor = '#007bff';
            }
        }

        // Registrazione degli Event Listener su ogni radio button
        paymentRadios.forEach(radio => {
            radio.addEventListener('change', updateDetails);
        });

        // Prima esecuzione forzata per allineare lo stato UI iniziale
        updateDetails();
    });
</script>
</body>
</html>