<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>Main Dashboard</h2>
        <p>
            Welcome, <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong>
            (<c:out value="${sessionScope.currentUser.clubPosition}"/> · Scope:
            <c:out value="${sessionScope.currentUser.scopeSummary}"/>)
        </p>
    </div>
    <span class="badge badge-role">Active Role: <c:out value="${sessionScope.currentUser.roleLabel}"/></span>
</div>

<!-- 4 Summary Cards (Live MySQL metrics for Programs, Workspaces & Registrations) -->
<section class="metrics-grid">
    <div class="metric-card">
        <div>
            <div class="metric-label">Active Programs</div>
            <div class="metric-value"><c:out value="${activeProgramCount}"/></div>
            <div class="metric-sub">
                <c:out value="${pendingApprovalCount}"/> proposal(s) awaiting Club Advisor review
            </div>
        </div>
        <div style="margin-top:12px;">
            <c:choose>
                <c:when test="${sessionScope.currentUser.clubAdvisor}">
                    <a href="${pageContext.request.contextPath}/uc/advisor-reviews" class="btn btn-primary btn-sm">
                        Review Proposals
                    </a>
                </c:when>
                <c:when test="${sessionScope.currentUser.canManagePrograms}">
                    <a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-outline btn-sm">
                        Manage Programs (UC-02)
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/uc/register" class="btn btn-outline btn-sm">
                        Browse Open Programs (UC-03)
                    </a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="metric-card">
        <div>
            <div class="metric-label">Program Groups</div>
            <div class="metric-value"><c:out value="${programGroupCount}"/></div>
            <div class="metric-sub">Active &amp; archived parent workspaces in MySQL</div>
        </div>
        <div style="margin-top:12px;">
            <c:choose>
                <c:when test="${sessionScope.currentUser.canManagePrograms}">
                    <a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-outline btn-sm">Open Workspaces</a>
                </c:when>
                <c:when test="${sessionScope.currentUser.clubAdvisor}">
                    <a href="${pageContext.request.contextPath}/uc/advisor-reviews" class="btn btn-outline btn-sm">Inspect Proposals</a>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-neutral">Committee Scope</span>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="metric-card">
        <div>
            <div class="metric-label">My Confirmed Registrations</div>
            <div class="metric-value"><c:out value="${myRegistrationCount}"/></div>
            <div class="metric-sub">Reserved participant seats in permata_db</div>
        </div>
        <div style="margin-top:12px;">
            <a href="${pageContext.request.contextPath}/uc/register" class="btn btn-outline btn-sm">Register / Manage (UC-03)</a>
        </div>
    </div>

    <div class="metric-card">
        <div>
            <div class="metric-label">Docs &amp; CRM Stubs</div>
            <div class="metric-value"><c:out value="${archivedDocCount}"/> / <c:out value="${sponsorCount}"/></div>
            <div class="metric-sub">Archived documents &amp; sponsor CRM directory</div>
        </div>
        <div style="margin-top:12px;" class="inline-actions">
            <a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-outline btn-sm">Docs (UC-04)</a>
            <a href="${pageContext.request.contextPath}/uc/sponsors" class="btn btn-outline btn-sm">CRM (UC-05)</a>
        </div>
    </div>
</section>

<!-- System Use Case & RBAC Overview Matrix -->
<section class="card">
    <div class="card-header">
        <h3>System Modules &amp; Server-Side Role Matrix</h3>
        <span class="badge badge-approved">MySQL Database: permata_db</span>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Module</th>
                <th>Module Name</th>
                <th>Authorized Role(s)</th>
                <th>Persistence &amp; Capabilities</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <tr>
                <td><strong>UC-01</strong></td>
                <td>Manage User Roles (RBAC)</td>
                <td>High Committee <em>(+ Club Advisor Endorsement)</em></td>
                <td>Lightweight preview stub for scoped committee role assignments</td>
                <td><a href="${pageContext.request.contextPath}/uc/rbac" class="btn btn-outline btn-sm">Open UC-01</a></td>
            </tr>
            <tr>
                <td><strong>UC-02</strong></td>
                <td>Manage &amp; Monitor Programs (Committee)</td>
                <td>High Committee, Executive Committee (Exco)</td>
                <td><strong>100% MySQL:</strong> Create &amp; edit programs, workspaces, task progress, annual branching (403 for others)</td>
                <td><a href="${pageContext.request.contextPath}/uc/programs" class="btn btn-primary btn-sm">Open UC-02</a></td>
            </tr>
            <tr>
                <td><strong>UC-02 (Advisor)</strong></td>
                <td>Advisor Proposal Reviews</td>
                <td>Club Advisor</td>
                <td><strong>100% MySQL:</strong> Inspect submitted program proposals, Approve or Reject with optional reason (403 for others)</td>
                <td><a href="${pageContext.request.contextPath}/uc/advisor-reviews" class="btn btn-primary btn-sm">Open Reviews</a></td>
            </tr>
            <tr>
                <td><strong>UC-03</strong></td>
                <td>View &amp; Register for Program</td>
                <td>General Member <em>(All authenticated users)</em></td>
                <td><strong>100% MySQL:</strong> Live open programs &amp; slot counts, transactional Register &amp; Cancel with row locking</td>
                <td><a href="${pageContext.request.contextPath}/uc/register" class="btn btn-primary btn-sm">Open UC-03</a></td>
            </tr>
            <tr>
                <td><strong>UC-04</strong></td>
                <td>Documentation &amp; Proposals</td>
                <td>High Committee, Executive Committee, Club Advisor</td>
                <td>Lightweight archive preview stub</td>
                <td><a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-outline btn-sm">Open UC-04</a></td>
            </tr>
            <tr>
                <td><strong>UC-05</strong></td>
                <td>Sponsorship Directory (CRM)</td>
                <td>High Committee, Executive Committee</td>
                <td>Lightweight sponsor CRM preview stub</td>
                <td><a href="${pageContext.request.contextPath}/uc/sponsors" class="btn btn-outline btn-sm">Open UC-05</a></td>
            </tr>
            </tbody>
        </table>
    </div>
</section>

<div class="grid-equal">
    <!-- Live Programs Snapshot from permata_db -->
    <section class="card">
        <div class="card-header">
            <h3>Club Programs Snapshot (permata_db)</h3>
            <span class="muted-text">My Confirmed Registrations: <strong><c:out value="${myRegistrationCount}"/></strong></span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Program</th>
                    <th>Date &amp; Venue</th>
                    <th>Slots</th>
                    <th>Approval Status</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty recentPrograms}">
                        <tr>
                            <td colspan="4" class="muted-text" style="text-align:center; padding:18px;">
                                No programs found in permata_db.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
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
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Recent Documentation Snapshot (Lightweight Stub) -->
    <section class="card">
        <div class="card-header">
            <h3>Club Archives Preview (UC-04 Stub)</h3>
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
