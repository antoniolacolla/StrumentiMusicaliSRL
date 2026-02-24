<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<style>
    /* Stile Header Moderno */
    .site-header { background: #ffffff; padding: 15px 40px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 4px 12px rgba(0,0,0,0.05); position: sticky; top: 0; z-index: 1000; border-bottom: 1px solid #eaeaea; }
    .site-header .logo a { color: #333; font-size: 1.8em; font-weight: 800; text-decoration: none; letter-spacing: -0.5px; }
    .site-header .logo a span { color: #ff9900; } /* Tocco di arancione sul logo */

    .nav-links { display: flex; align-items: center; gap: 20px; }
    .nav-links a { color: #555; text-decoration: none; font-weight: 600; font-size: 1.05em; transition: color 0.2s; }
    .nav-links a:hover { color: #007bff; }

    .user-badge { background: #f8f9fa; color: #333; padding: 8px 16px; border-radius: 50px; font-weight: bold; font-size: 0.95em; border: 1px solid #eaeaea; display: flex; align-items: center; gap: 8px; }

    .btn-header { padding: 8px 18px; border-radius: 6px; font-weight: bold; transition: all 0.2s; }
    .btn-cart-nav { background: #ff9900; color: white !important; }
    .btn-cart-nav:hover { background: #e68a00; transform: translateY(-2px); }
    .btn-login-nav { border: 2px solid #007bff; color: #007bff !important; }
    .btn-login-nav:hover { background: #007bff; color: white !important; }

    @media (max-width: 768px) {
        .site-header { flex-direction: column; padding: 15px; gap: 15px; }
        .nav-links { flex-wrap: wrap; justify-content: center; }
    }
</style>

<header class="site-header">
    <div class="logo">
        <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=HomeManagement.view">Strumenti<span>Musicali</span></a>
    </div>
    <nav class="nav-links">
        <c:choose>
            <c:when test="${not empty sessionScope.utenteLoggato}">
                <div class="user-badge">👤 Ciao, ${sessionScope.utenteLoggato.nome}</div>

                <c:if test="${sessionScope.utenteLoggato.ruolo == 'admin'}">
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.dashboard">👥 Utenti</a>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.catalogo">🎸 Catalogo</a>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=AdminManagement.ordini">📦 Ordini</a>
                </c:if>

                <c:if test="${sessionScope.utenteLoggato.ruolo == 'cliente'}">
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=OrderManagement.storicoOrdini">I Miei Ordini</a>
                    <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.view" class="btn-header btn-cart-nav">🛒 Carrello</a>
                </c:if>

                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.logout" style="color: #dc3545;">Esci</a>
            </c:when>

            <c:otherwise>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewRegistrazione">Registrati</a>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=UserManagement.viewLogin" class="btn-header btn-login-nav">Accedi</a>
                <a href="${pageContext.request.contextPath}/Dispatcher?controllerAction=CartManagement.view" class="btn-header btn-cart-nav">🛒 Carrello</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>