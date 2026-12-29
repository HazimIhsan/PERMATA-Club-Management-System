<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-01: Manage User Roles (RBAC)</h2>
        <p>Assign club-level and bureau/program-scoped permissions with UMT Club Advisor approval tracking.</p>
    </div>
    <span class="badge badge-role">Primary Actor: High Committee (Admin)</span>
</div>

<c:if test="${not sessionScope.currentUser.admin and not sessionScope.currentUser.advisor}">
    <div class="banner banner-warning">
        <div>
            <strong>RBAC Preview Mode:</strong> You are viewing as
            <strong><c:out value="${sessionScope.currentUser.roleLabel}"/></strong>.
            Submitting role edits triggers the Controller RBAC guard unless you switch to
            <strong>High Committee (Admin)</strong> (or <strong>UMT Club Advisor</strong> for endorsement) in the top bar.
        </div>
    </div>
</c:if>

<div class="grid-2col">
    <!-- Left Column: Committee & Member RBAC Table -->
    <section class="card">
        <div class="card-header">
            <h3>PERMATA Committee &amp; Member Roster</h3>
            <span class="muted-text">Click <strong>Edit Role/Scope</strong> to load a member into the RBAC form</span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>ID &amp; Name</th>
                    <th>System Role</th>
                    <th>Position &amp; RBAC Scope</th>
                    <th>Advisor Approval</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="u" items="${users}">
                    <tr class="<c:if test='${not empty selectedUser and selectedUser.userId == u.userId}'>row-selected</c:if>">
                        <td>
                            <strong><c:out value="${u.fullName}"/></strong><br>
                            <span class="muted-text"><c:out value="${u.userId}"/> · <c:out value="${u.email}"/></span>
                        </td>
                        <td>
                            <span class="badge badge-role"><c:out value="${u.roleLabel}"/></span>
                        </td>
                        <td>
                            <strong><c:out value="${u.clubPosition}"/></strong><br>
                            <span class="muted-text"><c:out value="${u.scopeSummary}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${u.advisorApprovalStatus == 'Approved'}">
                                    <span class="badge badge-approved">Approved</span>
                                </c:when>
                                <c:when test="${u.advisorApprovalStatus == 'Revision Requested'}">
                                    <span class="badge badge-rejected">Revision Requested</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-pending">Pending Advisor Approval</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/uc/rbac?editUser=${u.userId}"
                               class="btn btn-outline btn-sm">Edit Role/Scope</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Right Column: Role / Scope Edit Form + Advisor Endorsement Control -->
    <div>
        <section class="card">
            <div class="card-header">
                <h3>Edit Member Role &amp; RBAC Scope</h3>
                <c:if test="${not empty selectedUser}">
                    <span class="badge badge-neutral"><c:out value="${selectedUser.userId}"/></span>
                </c:if>
            </div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/uc/rbac">
                    <input type="hidden" name="action" value="updateRole">

                    <div class="form-group">
                        <label for="rbacUserSelect">Target Club Member</label>
                        <select id="rbacUserSelect" name="userId" class="form-control">
                            <c:forEach var="u" items="${users}">
                                <option value="${u.userId}"
                                        <c:if test="${not empty selectedUser and selectedUser.userId == u.userId}">selected</c:if>>
                                    <c:out value="${u.userId}"/> — <c:out value="${u.fullName}"/> (<c:out value="${u.roleLabel}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-grid">
                        <div class="form-group">
                            <label for="roleCodeSelect">Assigned RBAC Role</label>
                            <select id="roleCodeSelect" name="roleCode" class="form-control">
                                <option value="ADMIN" <c:if test="${selectedUser.roleCode == 'ADMIN'}">selected</c:if>>
                                    High Committee (Admin)
                                </option>
                                <option value="EXCO" <c:if test="${selectedUser.roleCode == 'EXCO'}">selected</c:if>>
                                    Executive Committee (Exco)
                                </option>
                                <option value="MEMBER" <c:if test="${selectedUser.roleCode == 'MEMBER'}">selected</c:if>>
                                    General Member
                                </option>
                                <option value="ADVISOR" <c:if test="${selectedUser.roleCode == 'ADVISOR'}">selected</c:if>>
                                    UMT Club Advisor
                                </option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="academicSessionInput">Academic Tenure</label>
                            <input type="text" id="academicSessionInput" name="academicSession" class="form-control"
                                   value="<c:out value='${not empty selectedScope ? selectedScope.academicSession : "2026/2027"}'/>"
                                   required>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="positionTitleInput">Club Position / Committee Portfolio Title</label>
                        <input type="text" id="positionTitleInput" name="positionTitle" class="form-control"
                               value="<c:out value='${selectedUser.clubPosition}'/>"
                               placeholder="e.g., Exco Sponsorship & External Relations" required>
                    </div>

                    <div class="form-group">
                        <label for="scopeTypeSelect">Permission Scope Boundary</label>
                        <select id="scopeTypeSelect" name="scopeType" class="form-control">
                            <option value="Global Club Scope"
                                    <c:if test="${selectedScope.scopeType == 'Global Club Scope'}">selected</c:if>>
                                Global Club Scope (All Modules &amp; Bureaus)
                            </option>
                            <option value="Bureau Scope"
                                    <c:if test="${selectedScope.scopeType == 'Bureau Scope'}">selected</c:if>>
                                Bureau Scope (Functional Portfolio Only)
                            </option>
                            <option value="Program Group Scope"
                                    <c:if test="${selectedScope.scopeType == 'Program Group Scope'}">selected</c:if>>
                                Program Group Scope (Restricted to Assigned Event Workspace)
                            </option>
                            <option value="Member Scope"
                                    <c:if test="${selectedScope.scopeType == 'Member Scope'}">selected</c:if>>
                                Member Self-Service Scope (View &amp; Register Only)
                            </option>
                            <option value="Advisory Oversight"
                                    <c:if test="${selectedScope.scopeType == 'Advisory Oversight'}">selected</c:if>>
                                Advisory Oversight (Endorsements &amp; Governance)
                            </option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="scopeTargetInput">Scoped Workspace / Bureau Target</label>
                        <input type="text" id="scopeTargetInput" name="scopeTarget" class="form-control"
                               list="scopeTargetSuggestions"
                               value="<c:out value='${not empty selectedScope ? selectedScope.scopeTarget : "Bureau of Programs"}'/>"
                               placeholder="e.g., PG-2026-01 (PERMATA TechFest 2026)" required>
                        <datalist id="scopeTargetSuggestions">
                            <option value="All PERMATA Modules, Bureaus & RBAC"/>
                            <option value="Bureau of Programs & Technical Innovation"/>
                            <option value="Sponsorship CRM Directory & Corporate Outreach"/>
                            <c:forEach var="pg" items="${programGroups}">
                                <option value="${pg.groupId} (${pg.groupName})"/>
                            </c:forEach>
                        </datalist>
                    </div>

                    <button type="submit" class="btn btn-primary" style="width:100%;">
                        Save Role &amp; Scope Assignment (Mock -> Pending Advisor Approval)
                    </button>
                </form>
            </div>
        </section>

        <!-- Club Advisor RBAC Endorsement Card -->
        <c:if test="${not empty selectedUser}">
            <section class="card">
                <div class="card-header">
                    <h3>UMT Club Advisor Endorsement (Mock)</h3>
                    <c:choose>
                        <c:when test="${selectedUser.advisorApprovalStatus == 'Approved'}">
                            <span class="badge badge-approved">Approved</span>
                        </c:when>
                        <c:when test="${selectedUser.advisorApprovalStatus == 'Revision Requested'}">
                            <span class="badge badge-rejected">Revision Requested</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-pending">Pending Advisor Approval</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="card-body">
                    <p class="muted-text" style="margin-top:0;">
                        Simulate Club Advisor verification for <strong><c:out value="${selectedUser.fullName}"/></strong>
                        (<c:out value="${selectedUser.userId}"/>). Last updated:
                        <c:out value="${not empty selectedScope ? selectedScope.updatedAt : 'N/A'}"/>.
                    </p>
                    <form method="post" action="${pageContext.request.contextPath}/uc/rbac" class="inline-actions">
                        <input type="hidden" name="action" value="advisorEndorse">
                        <input type="hidden" name="userId" value="${selectedUser.userId}">
                        <button type="submit" name="decision" value="Approved" class="btn btn-success btn-sm">
                            Endorse &amp; Approve Role
                        </button>
                        <button type="submit" name="decision" value="Revision Requested" class="btn btn-danger btn-sm">
                            Request Revision
                        </button>
                    </form>
                </div>
            </section>
        </c:if>
    </div>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
