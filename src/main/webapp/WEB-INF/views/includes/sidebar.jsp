<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<aside class="sidebar">
    <div class="sidebar-brand">
        <span class="brand-badge">UMT · FSKM</span>
        <h1>PERMATA CMS</h1>
        <p>PERMATA Club Management System</p>
    </div>

    <div class="sidebar-section-label">Core Navigation</div>
    <ul class="sidebar-nav">
        <li>
            <a href="${pageContext.request.contextPath}/dashboard"
               class="sidebar-link <c:if test="${activeNav == 'dashboard'}">active</c:if>">
                <span class="uc-tag">HOME</span>
                <span>Main Dashboard</span>
            </a>
        </li>
    </ul>

    <div class="sidebar-section-label">System Use Cases</div>
    <ul class="sidebar-nav">
        <li>
            <a href="${pageContext.request.contextPath}/uc/rbac"
               class="sidebar-link <c:if test="${activeNav == 'rbac'}">active</c:if>">
                <span class="uc-tag">UC-01</span>
                <span>Manage User Roles (RBAC)</span>
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/uc/programs"
               class="sidebar-link <c:if test="${activeNav == 'programs'}">active</c:if>">
                <span class="uc-tag">UC-02</span>
                <span>Manage &amp; Monitor Programs</span>
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/uc/advisor-reviews"
               class="sidebar-link <c:if test="${activeNav == 'advisorReviews'}">active</c:if>">
                <span class="uc-tag">ADV</span>
                <span>Advisor Proposal Reviews</span>
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/uc/register"
               class="sidebar-link <c:if test="${activeNav == 'register'}">active</c:if>">
                <span class="uc-tag">UC-03</span>
                <span>View &amp; Register for Program</span>
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/uc/docs"
               class="sidebar-link <c:if test="${activeNav == 'docs'}">active</c:if>">
                <span class="uc-tag">UC-04</span>
                <span>Documentation &amp; Proposals</span>
            </a>
        </li>
        <li>
            <a href="${pageContext.request.contextPath}/uc/sponsors"
               class="sidebar-link <c:if test="${activeNav == 'sponsors'}">active</c:if>">
                <span class="uc-tag">UC-05</span>
                <span>Sponsorship Directory (CRM)</span>
            </a>
        </li>
    </ul>

    <div class="sidebar-section-label">External Portals</div>
    <ul class="sidebar-nav">
        <li>
            <a href="https://mynemo.umt.edu.my" target="_blank" rel="noopener noreferrer" class="sidebar-link"
               onclick="return triggerExternalMock('MyNemo Student & Student Affairs Portal (mynemo.umt.edu.my)')">
                <span class="uc-tag">EXT</span>
                <span>MyNemo Portal</span>
            </a>
        </li>
        <li>
            <a href="https://drive.google.com" target="_blank" rel="noopener noreferrer" class="sidebar-link"
               onclick="return triggerExternalMock('PERMATA Shared Google Drive Repository')">
                <span class="uc-tag">EXT</span>
                <span>Google Drive Archive</span>
            </a>
        </li>
    </ul>

    <div class="sidebar-footer">
        <div class="muted-text" style="color:#94a3b8; margin-bottom:10px;">
            ID: <strong style="color:#e2e8f0;"><c:out value="${sessionScope.currentUser.userId}"/></strong><br>
            <c:out value="${sessionScope.currentUser.clubPosition}"/>
        </div>
        <a href="${pageContext.request.contextPath}/logout" class="sidebar-logout">
            Sign Out
        </a>
    </div>
</aside>
