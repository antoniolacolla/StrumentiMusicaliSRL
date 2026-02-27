<%-- ====================================================================
     1. DIRETTIVE DI PAGINA E JSTL
     ==================================================================== --%>
<%-- Importazione della Core Tag Library (c) di JSTL per le strutture di controllo logico (if, choose, loop) --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%-- Configurazione della pagina: imposta UTF-8 e assicura che la Expression Language (EL, i dollari ${})
     venga interpretata correttamente dal Servlet Container (Tomcat). --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>

<%-- ====================================================================
     2. CRITICAL CSS (Stile del Componente)
     ==================================================================== --%>
<%-- NOTA ARCHITETTURALE: L'inclusione del CSS direttamente nel componente (Critical Path CSS)
     garantisce che l'header, essendo la prima cosa che l'utente vede, venga renderizzato
     istantaneamente senza attendere il download di file CSS esterni (prevenendo il Flash of Unstyled Content). --%>
<style>
    /* * STICKY HEADER PATTERN
     * position: sticky combinato con top: 0 assicura che la barra di navigazione
     * rimanga sempre "ancorata" alla parte superiore dello schermo durante lo scroll,
     * massimizzando l'usabilità (UX). Il parametro z-index: 1000 garantisce che
     * sovrascriva visivamente qualsiasi altro contenuto della pagina.
     */
    .site-header { background: #ffffff; padding: 15px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 12px rgba(0,0,0,0.05); position: sticky; top: 0; z-index: 1000; border-bottom: 1px solid #eaeaea; }

    /* Brand Logo con tipografia enfatizzata */
    .site-header .logo a { color: #333; font-size: 1.8em; font-weight: 800; text-decoration: none; letter-spacing: -0.5px; }
    .site-header .logo a span { color: #ff9900; }

    /* Flexbox per l'allineamento orizzontale dei link di navigazione */
    .nav-links { display: flex; align-items: center; gap: 20px; }
    .nav-links a { color: #555; text-decoration: none; font-weight: 600; font-size: 1.05em; transition: color 0.2s; }
    .nav-links a:hover { color: #007bff; }

    /* Elemento UI dinamico per il feedback dello stato di autenticazione */
    .user-badge { background: #f8f9fa; color: #333; padding: 8px 16px; border-radius: 50px; font-weight: bold; font-size: 0.95em; border: 1px solid #eaeaea; display: flex; align-items: center; gap: 8px; }

    /* Classi di utilità per i pulsanti Call-to-Action (CTA) */
    .btn-header { padding: 8px 18px; border-radius: 6px; font-weight: bold; transition: all 0.2s; }
    .btn-cart-nav { background: #ff9900; color: white !important; }
    /* Micro-interazione: elevazione sull'asse Y per simulare la pressione del tasto */
    .btn-cart-nav:hover { background: #e68a00; transform: translateY(-2px); }
    .btn-login-nav { border: 2px solid #007bff; color: #007bff !important; }
    .btn-login-nav:hover { background: #007bff; color: white !important; }

    /* Responsive Web Design: al di sotto dei 768px (Tablet/Mobile) l'header diventa una colonna */
    @media (max-width: 768px) {
        .site-header { flex-direction: column; padding: 15px; gap: 15px; }
        .nav-links { flex-wrap: wrap; justify-content: center; }
    }
</style>

<%-- ====================================================================
     3. STRUTTURA SEMANTICA E LOGICA DI PRESENTAZIONE (MVC View)
     ==================================================================== --%>
<header class="site-header">
    <%-- IL FRONT CONTROLLER PATTERN:
         Tutti i link non puntano mai fisicamente a un file .jsp, ma invocano il Dispatcher
         passando il parametro "controllerAction". Questo nasconde la struttura fisica del server. --%>
    <div class="logo">
        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=HomeManagement.view">Strumenti<span>Musicali</span></a>
    </div>

    <nav class="nav-links">

        <%-- ====================================================================
             4. NAVIGAZIONE UNIVERSALE (Information Architecture)
             ==================================================================== --%>
        <%-- Questo link è posizionato FUORI dal costrutto <c:choose> perché rappresenta
             il core business dell'applicazione. Deve essere accessibile a tutti gli utenti:
             Guest (non loggati), Clienti e Amministratori.
             Il CSS inline aggiunge un separatore visivo (border-right) per distaccare
             la navigazione pubblica da quella personale/autenticata. --%>
        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CatalogManagement.viewCatalogo"
           style="color: #333; font-size: 1.1em; border-right: 2px solid #eaeaea; padding-right: 20px;">
            Catalogo
        </a>

        <%-- IL COSTRUTTO CHOOSE (L'equivalente dello Switch/If-Else in JSTL) --%>
        <c:choose>
            <%-- SEZIONE A: STATO AUTENTICATO (Utente presente nel Session Scope) --%>
            <c:when test="${not empty sessionScope.utenteLoggato}">

                <%-- Data Binding tramite Expression Language (EL) per salutare l'utente --%>
                <div class="user-badge">👤 Ciao, ${sessionScope.utenteLoggato.nome}</div>

                <%-- ====================================================================
                     VIEW-LEVEL ROLE-BASED ACCESS CONTROL (RBAC)
                     ==================================================================== --%>
                <%-- I link sensibili vengono renderizzati nel DOM SOLO SE il ruolo dell'utente
                     corrisponde ad 'admin'. Questo previene click non autorizzati. --%>
                <c:if test="${sessionScope.utenteLoggato.ruolo == 'admin'}">
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.dashboard">👥 Utenti</a>
                    <%-- Nota: Questo link porta al Back-Office gestionale,
                         non alla vetrina pubblica del catalogo. --%>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.catalogo">🎸 G. Catalogo</a>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.ordini">📦 G. Ordini</a>
                </c:if>

                <%-- Interfaccia dedicata esclusivamente al cliente standard --%>
                <c:if test="${sessionScope.utenteLoggato.ruolo == 'cliente'}">
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.storicoOrdini">I Miei Ordini</a>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.view" class="btn-header btn-cart-nav">🛒 Carrello</a>
                </c:if>

                <%-- Azione di distruzione del contesto di sicurezza (Logout) --%>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.logout" style="color: #dc3545;">Esci</a>
            </c:when>

            <%-- SEZIONE B: STATO ANONIMO / OSPITE --%>
            <c:otherwise>
                <%-- All'utente non loggato vengono proposti i flussi di Onboarding (Registrazione/Login)
                     e la possibilità di visionare il carrello temporaneo salvato nei Cookie. --%>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewRegistrazione">Registrati</a>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewLogin" class="btn-header btn-login-nav">Accedi</a>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.view" class="btn-header btn-cart-nav">🛒 Carrello</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>