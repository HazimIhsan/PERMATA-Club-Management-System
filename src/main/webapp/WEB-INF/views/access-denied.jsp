<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>403 Forbidden — Access Denied</h2>
        <p>Server-side role authorization blocked access to this resource.</p>
    </div>
    <span class="badge badge-rejected">HTTP 403</span>
</div>

<section class="card" style="border-color:var(--rose-border);">
    <div class="card-header" style="background:var(--rose-bg);">
        <h3 style="color:var(--rose-text);">Insufficient Role Permissions</h3>
        <span class="badge badge-role">Current Role: <c:out value="${sessionScope.currentUser.roleLabel}"/></span>
    </div>
    <div class="card-body">
        <p style="margin-top:0; font-size:14.5px;">
            <c:out value="${not empty deniedReason ? deniedReason : 'Your account role does not have permission to perform this action.'}"/>
        </p>

        <ul class="detail-list" style="margin:14px 0 20px;">
            <li>
                <span class="muted-text">Signed-In User</span>
                <strong><c:out value="${sessionScope.currentUser.fullName}"/> (<c:out value="${sessionScope.currentUser.userId}"/>)</strong>
            </li>
            <li>
                <span class="muted-text">Active Role Code</span>
                <strong><c:out value="${sessionScope.currentUser.roleCode}"/> (<c:out value="${sessionScope.currentUser.roleLabel}"/>)</strong>
            </li>
            <li>
                <span class="muted-text">Required Role(s)</span>
                <strong><c:out value="${not empty requiredRoles ? requiredRoles : 'Authorized Officer Role'}"/></strong>
            </li>
        </ul>

        <div class="inline-actions">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">
                Return to Main Dashboard
            </a>
            <c:if test="${sessionScope.currentUser.clubAdvisor}">
                <a href="${pageContext.request.contextPath}/uc/advisor-reviews" class="btn btn-navy">
                    Open Advisor Proposal Reviews
                </a>
            </c:if>
            <c:if test="${sessionScope.currentUser.canManagePrograms}">
                <a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-navy">
                    Open Manage &amp; Monitor Programs
                </a>
            </c:if>
            <a href="${pageContext.request.contextPath}/uc/register" class="btn btn-outline">
                Browse &amp; Register for Programs (UC-03)
            </a>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
