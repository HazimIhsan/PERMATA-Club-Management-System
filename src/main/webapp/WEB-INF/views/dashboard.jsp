<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<!-- Prominent 30% Prototype — Dummy Data Notice & One-Click Reset -->
<div class="banner banner-prototype">
    <div>
        <strong>30% Prototype — Dummy Data Mode:</strong>
        All statistics, approvals, workspace branches, and registrations below run against the in-memory
        <code>DemoStore</code> model via strict MVC Servlets (no SQL database required).
    </div>
    <form method="post" action="${pageContext.request.contextPath}/dashboard" style="margin:0;">
        <input type="hidden" name="action" value="resetDemo">
        <button type="submit" class="btn btn-outline btn-sm">Reset All Mock Data</button>
    </form>
</div>

<div class="page-header">
    <div>
        <h2>Main Dashboard</h2>
        <p>
            Welcome, <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong>
            (<c:out value="${sessionScope.currentUser.clubPosition}"/> · Scope:
            <c:out value="${sessionScope.currentUser.scopeSummary}"/>)
        </p>
    </div>
</div>

<!-- 4 Required Summary Cards -->
<section class="metrics-grid">
    <div class="metric-card">
        <div>
            <div class="metric-label">Active Programs (2026)</div>
            <div class="metric-value"><c:out value="${activeProgramCount}"/></div>
            <div class="metric-sub">
                <c:out value="${pendingApprovalCount}"/> proposal(s) awaiting Advisor review
            </div>
        </div>
        <div style="margin-top:12px;">
            <a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-outline btn-sm">Manage Programs (UC-02)</a>
        </div>
    </div>

    <div class="metric-card">
        <div>
            <div class="metric-label">Program Groups</div>
            <div class="metric-value"><c:out value="${programGroupCount}"/></div>
            <div class="metric-sub">Active &amp; prior-year reference workspaces</div>
        </div>
        <div style="margin-top:12px;">
            <a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-outline btn-sm">Open Workspaces</a>
        </div>
    </div>

    <div class="metric-card">
        <div>
            <div class="metric-label">Archived Docs &amp; Proposals</div>
            <div class="metric-value"><c:out value="${archivedDocCount}"/></div>
            <div class="metric-sub">Kertas Kerja, post-mortems &amp; minutes</div>
        </div>
        <div style="margin-top:12px;">
            <a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-outline btn-sm">Browse Archive (UC-04)</a>
        </div>
    </div>

    <div class="metric-card">
        <div>
            <div class="metric-label">CRM Sponsors</div>
            <div class="metric-value"><c:out value="${sponsorCount}"/></div>
            <div class="metric-sub">Corporate &amp; Kuala Nerus local partners</div>
        </div>
        <div style="margin-top:12px;">
            <a href="${pageContext.request.contextPath}/uc/sponsors" class="btn btn-outline btn-sm">Open CRM (UC-05)</a>
        </div>
    </div>
</section>

<!-- Use Case Navigation & RBAC Actor Matrix -->
<section class="card">
    <div class="card-header">
        <h3>System Use Case Walkthrough Matrix (UC-01 to UC-05)</h3>
        <span class="badge badge-role">Active Session Role: <c:out value="${sessionScope.currentUser.roleLabel}"/></span>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Use Case</th>
                <th>Module Name</th>
                <th>Primary Actor(s) (UML Use Case Diagram)</th>
                <th>30% Prototype MVC Capabilities</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <tr>
                <td><strong>UC-01</strong></td>
                <td>Manage User Roles (RBAC)</td>
                <td>High Committee (Admin) <em>(+ Advisor Endorsement)</em></td>
                <td>Committee roster, scoped RBAC assignment form, Advisor approval status badge</td>
                <td><a href="${pageContext.request.contextPath}/uc/rbac" class="btn btn-primary btn-sm">Open UC-01</a></td>
            </tr>
            <tr>
                <td><strong>UC-02</strong></td>
                <td>Manage &amp; Monitor Programs</td>
                <td>Executive Committee (Exco), High Committee, UMT Club Advisor</td>
                <td>Create proposal, Advisor approve/reject, branch past edition, workspace tasks &amp; RBAC scope</td>
                <td><a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-primary btn-sm">Open UC-02</a></td>
            </tr>
            <tr>
                <td><strong>UC-03</strong></td>
                <td>View &amp; Register for Program</td>
                <td>General Member <em>(All club members)</em></td>
                <td>Program details, live slot counter, Register / Cancel toggles, 0-slot capacity check</td>
                <td><a href="${pageContext.request.contextPath}/uc/register" class="btn btn-primary btn-sm">Open UC-03</a></td>
            </tr>
            <tr>
                <td><strong>UC-04</strong></td>
                <td>Manage Documentation &amp; Proposals</td>
                <td>Executive Committee (Exco), High Committee, UMT Club Advisor</td>
                <td>Keyword/type/year filter, dummy Kertas Kerja upload, metadata preview &amp; download mock</td>
                <td><a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-primary btn-sm">Open UC-04</a></td>
            </tr>
            <tr>
                <td><strong>UC-05</strong></td>
                <td>Manage Sponsorship Directory (CRM)</td>
                <td>Executive Committee (Exco), High Committee</td>
                <td>Sponsor CRM table, keyword/status search &amp; sorting, Add / Update Sponsor form</td>
                <td><a href="${pageContext.request.contextPath}/uc/sponsors" class="btn btn-primary btn-sm">Open UC-05</a></td>
            </tr>
            </tbody>
        </table>
    </div>
</section>

<div class="grid-equal">
    <!-- 2026 Programs Snapshot -->
    <section class="card">
        <div class="card-header">
            <h3>2026 Club Programs Snapshot</h3>
            <span class="muted-text">My Confirmed Registrations: <strong><c:out value="${myRegistrationCount}"/></strong></span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Program</th>
                    <th>Date &amp; Venue</th>
                    <th>Slots</th>
                    <th>Status</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="prog" items="${recentPrograms}">
                    <tr>
                        <td>
                            <strong><c:out value="${prog.title}"/></strong><br>
                            <span class="muted-text"><c:out value="${prog.programId}"/> · Workspace <c:out value="${prog.programGroupId}"/></span>
                        </td>
                        <td>
                            <c:out value="${prog.date}"/><br>
                            <span class="muted-text"><c:out value="${prog.venue}"/></span>
                        </td>
                        <td>
                            <c:out value="${prog.registeredCount}"/> / <c:out value="${prog.capacity}"/>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${prog.approvalStatus == 'Approved'}">
                                    <span class="badge badge-approved">Approved</span>
                                </c:when>
                                <c:when test="${prog.approvalStatus == 'Rejected'}">
                                    <span class="badge badge-rejected">Rejected</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-pending"><c:out value="${prog.approvalStatus}"/></span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Recent Documentation Snapshot -->
    <section class="card">
        <div class="card-header">
            <h3>Recent Proposals &amp; Club Archives</h3>
            <a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-outline btn-sm">View All</a>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Document Title</th>
                    <th>Type / Year</th>
                    <th>Review Status</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="doc" items="${recentDocuments}" end="4">
                    <tr>
                        <td>
                            <strong><c:out value="${doc.title}"/></strong><br>
                            <span class="muted-text"><c:out value="${doc.fileName}"/></span>
                        </td>
                        <td>
                            <c:out value="${doc.docType}"/><br>
                            <span class="muted-text">Edition <c:out value="${doc.year}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${doc.reviewStatus == 'Approved'}">
                                    <span class="badge badge-approved">Approved</span>
                                </c:when>
                                <c:when test="${doc.reviewStatus == 'Archived'}">
                                    <span class="badge badge-neutral">Archived</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-pending"><c:out value="${doc.reviewStatus}"/></span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
