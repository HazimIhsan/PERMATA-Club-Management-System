<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty pageTitle ? pageTitle : 'PERMATA Club Management System (30% Prototype)'}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<div class="app-shell">

    <jsp:include page="/WEB-INF/views/includes/sidebar.jsp"/>

    <div class="main-area">
        <!-- Persistent Top Bar with 30% Prototype Indicator & Instant Demo Role Switcher -->
        <header class="topbar">
            <div class="topbar-left">
                <span class="proto-pill">30% Prototype — Dummy Data (No SQL / In-Memory MVC)</span>
            </div>

            <div class="topbar-right">
                <div class="user-chip">
                    <span class="user-chip-name"><c:out value="${sessionScope.currentUser.fullName}"/></span>
                    <span class="user-chip-role"><c:out value="${sessionScope.currentUser.roleLabel}"/></span>
                </div>

                <form class="role-switcher-form" method="post" action="${pageContext.request.contextPath}/switch-role">
                    <input type="hidden" name="returnTo" value="${fn:escapeXml(currentReturnPath)}">
                    <label for="quickRoleSwitch">Switch Demo Role:</label>
                    <select id="quickRoleSwitch" name="role" onchange="this.form.submit()">
                        <option value="ADMIN" <c:if test="${sessionScope.currentUser.roleCode == 'ADMIN'}">selected</c:if>>
                            High Committee (Admin)
                        </option>
                        <option value="EXCO" <c:if test="${sessionScope.currentUser.roleCode == 'EXCO'}">selected</c:if>>
                            Executive Committee (Exco)
                        </option>
                        <option value="MEMBER" <c:if test="${sessionScope.currentUser.roleCode == 'MEMBER'}">selected</c:if>>
                            General Member
                        </option>
                        <option value="ADVISOR" <c:if test="${sessionScope.currentUser.roleCode == 'ADVISOR'}">selected</c:if>>
                            UMT Club Advisor
                        </option>
                    </select>
                    <button type="submit" class="btn btn-outline btn-sm">Apply</button>
                </form>
            </div>
        </header>

        <main class="content-container">
            <!-- Non-blocking placeholder notice for optional external sidebar links -->
            <div id="externalMockToast" class="ext-toast" role="status">
                <span id="externalMockToastText">External portal placeholder</span>
                <button type="button" class="btn btn-outline btn-sm" onclick="dismissExternalMock()">Dismiss</button>
            </div>

            <!-- Controller-forwarded / Post-Redirect-Get (PRG) Status Banner -->
            <c:if test="${not empty flashMessage}">
                <div class="banner banner-${fn:escapeXml(not empty flashType ? flashType : 'info')}" role="alert">
                    <div>
                        <strong>MVC Status:</strong> <c:out value="${flashMessage}"/>
                    </div>
                </div>
            </c:if>
