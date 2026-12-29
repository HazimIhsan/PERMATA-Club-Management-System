<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-02: Manage &amp; Monitor Programs</h2>
        <p>Create program proposals, branch annual workspaces from past editions, and track program-scoped RBAC &amp; task progress.</p>
    </div>
    <span class="badge badge-role">Actors: Exco · High Committee · UMT Club Advisor</span>
</div>

<div class="grid-2col">
    <!-- Left Column: Program Group Workspaces + "Create Branch from Past Edition" -->
    <div>
        <section class="card">
            <div class="card-header">
                <h3>Program Group Workspaces</h3>
                <span class="muted-text">Select any workspace to inspect tasks, RBAC scope &amp; Advisor review</span>
            </div>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>Workspace / Edition</th>
                        <th>Lineage</th>
                        <th>Progress</th>
                        <th>Status</th>
                        <th>Workspace</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="pg" items="${programGroups}">
                        <tr class="<c:if test='${not empty selectedGroup and selectedGroup.groupId == pg.groupId}'>row-selected</c:if>">
                            <td>
                                <strong><c:out value="${pg.groupName}"/></strong><br>
                                <span class="muted-text">
                                    <c:out value="${pg.groupId}"/> · Edition <c:out value="${pg.editionYear}"/> · Lead: <c:out value="${pg.leadDirector}"/>
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty pg.branchedFromGroupId}">
                                        <span class="badge badge-branch">Branched from <c:out value="${pg.branchedFromGroupId}"/></span>
                                    </c:when>
                                    <c:when test="${pg.editionYear < 2026}">
                                        <span class="badge badge-neutral">Past Edition Reference</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-neutral">New Program Group</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td style="min-width:110px;">
                                <div style="font-size:11.5px; font-weight:700; margin-bottom:3px;">
                                    <c:out value="${pg.progressPercent}"/>%
                                </div>
                                <div class="progress-track">
                                    <div class="progress-fill" style="width:${pg.progressPercent}%;"></div>
                                </div>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${pg.workspaceStatus == 'Active Workspace' or pg.workspaceStatus == 'Active Workspace (Branched)'}">
                                        <span class="badge badge-approved"><c:out value="${pg.workspaceStatus}"/></span>
                                    </c:when>
                                    <c:when test="${pg.workspaceStatus == 'Revision Required'}">
                                        <span class="badge badge-rejected">Revision Required</span>
                                    </c:when>
                                    <c:when test="${pg.workspaceStatus == 'Archived Reference'}">
                                        <span class="badge badge-neutral">Archived Reference</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-pending"><c:out value="${pg.workspaceStatus}"/></span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/uc/programs?groupId=${pg.groupId}#workspace-panel"
                                   class="btn btn-outline btn-sm">Open</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>

        <!-- Annual Continuity Feature: Create Branch from Past Edition -->
        <section class="card">
            <div class="card-header">
                <h3>Annual Continuity: Create Branch from Past Edition</h3>
                <span class="badge badge-branch">Repeating Program Flow</span>
            </div>
            <div class="card-body">
                <p class="muted-text" style="margin-top:0;">
                    Matches UC-02 Activity Diagram (<em>"Repeating (annual) program? &rarr; Select prior-year program group &rarr; Create branch group"</em>)
                    by linking historical post-mortems and checklists as read-only reference.
                </p>
                <form method="post" action="${pageContext.request.contextPath}/uc/programs">
                    <input type="hidden" name="action" value="branchPastEdition">
                    <div class="form-grid">
                        <div class="form-group">
                            <label for="priorGroupSelect">Prior-Year Program Group</label>
                            <select id="priorGroupSelect" name="priorGroupId" class="form-control">
                                <c:forEach var="pastPg" items="${pastProgramGroups}">
                                    <option value="${pastPg.groupId}">
                                        <c:out value="${pastPg.groupId}"/> — <c:out value="${pastPg.groupName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="newEditionTitleInput">New 2026 Branched Edition Title</label>
                            <input type="text" id="newEditionTitleInput" name="newEditionTitle" class="form-control"
                                   placeholder="e.g., PERMATA E-Sports & GameDev Cup 2026">
                        </div>
                    </div>
                    <button type="submit" class="btn btn-navy">
                        Create Branch from Past Edition (Mock)
                    </button>
                </form>
            </div>
        </section>
    </div>

    <!-- Right Column: Create Program Proposal Form -->
    <section class="card">
        <div class="card-header">
            <h3>Create New Program Proposal</h3>
            <span class="badge badge-pending">Submits to Club Advisor</span>
        </div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/uc/programs">
                <input type="hidden" name="action" value="createProgram">

                <div class="form-group">
                    <label for="progTitleInput">Program Title *</label>
                    <input type="text" id="progTitleInput" name="title" class="form-control"
                           placeholder="e.g., PERMATA Cloud & DevOps Workshop 2026" required>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="progDateInput">Event Date *</label>
                        <input type="date" id="progDateInput" name="date" class="form-control" value="2026-12-12" required>
                    </div>
                    <div class="form-group">
                        <label for="progTimeInput">Time</label>
                        <input type="text" id="progTimeInput" name="time" class="form-control" value="09:00 AM - 04:30 PM">
                    </div>
                </div>

                <div class="form-group">
                    <label for="progVenueInput">Venue (UMT Campus / External) *</label>
                    <input type="text" id="progVenueInput" name="venue" class="form-control"
                           placeholder="e.g., Makmal Komputer 2, FSKM UMT" required>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="progBudgetInput">Estimated Budget (RM) *</label>
                        <input type="number" step="0.01" min="0" id="progBudgetInput" name="budgetRm"
                               class="form-control" value="1500.00" required>
                    </div>
                    <div class="form-group">
                        <label for="progCapInput">Participant Capacity</label>
                        <input type="number" min="5" id="progCapInput" name="capacity"
                               class="form-control" value="80" required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="repeatingSelect">Program Continuity Type</label>
                    <select id="repeatingSelect" name="repeatingAnnual" class="form-control"
                            onchange="togglePriorEditionSelect(this)">
                        <option value="no">New Program (Initialize fresh Program Group)</option>
                        <option value="yes">Repeating Annual Program (Link prior-year reference)</option>
                    </select>
                </div>

                <div class="form-group" id="priorEditionGroupWrap" style="display:none;">
                    <label for="createPriorRefSelect">Reference Prior-Year Program Group</label>
                    <select id="createPriorRefSelect" name="priorProgramGroupId" class="form-control">
                        <c:forEach var="pastPg" items="${pastProgramGroups}">
                            <option value="${pastPg.groupId}">
                                <c:out value="${pastPg.groupId}"/> — <c:out value="${pastPg.groupName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="progObjInput">Objectives &amp; Scope Summary *</label>
                    <textarea id="progObjInput" name="objectives" class="form-control"
                              placeholder="State key learning outcomes, target FSKM students, and expected deliverables..."
                              required></textarea>
                </div>

                <button type="submit" class="btn btn-primary" style="width:100%;">
                    Submit Program Proposal for Advisor Approval
                </button>
            </form>
        </div>
    </section>
</div>

<!-- Selected Program Group Workspace Inspector (RBAC Scope Preview + Task/Progress + Updates + Advisor Review) -->
<c:if test="${not empty selectedGroup}">
    <section class="card" id="workspace-panel">
        <div class="card-header">
            <div>
                <h3>
                    Active Workspace Inspector: <c:out value="${selectedGroup.groupName}"/>
                    (<c:out value="${selectedGroup.groupId}"/>)
                </h3>
                <c:if test="${not empty selectedGroup.branchedFromLabel}">
                    <span class="muted-text">
                        Reference Lineage: Branched from <strong><c:out value="${selectedGroup.branchedFromLabel}"/></strong>
                    </span>
                </c:if>
            </div>
            <div>
                <span class="badge badge-role">Completion: <c:out value="${selectedGroup.progressPercent}"/>%</span>
            </div>
        </div>

        <div class="card-body">
            <!-- Linked Program Proposal Summary & Club Advisor Approval Controls -->
            <c:if test="${not empty selectedProgram}">
                <div class="banner banner-info" style="flex-wrap:wrap;">
                    <div>
                        <strong>Proposal Status (<c:out value="${selectedProgram.programId}"/>):</strong>
                        <c:out value="${selectedProgram.approvalStatus}"/> ·
                        Date: <c:out value="${selectedProgram.date}"/> ·
                        Venue: <c:out value="${selectedProgram.venue}"/> ·
                        Budget: RM <c:out value="${selectedProgram.budgetRm}"/> ·
                        <em>Advisor Note: "<c:out value="${selectedProgram.advisorFeedback}"/>"</em>
                    </div>

                    <form method="post" action="${pageContext.request.contextPath}/uc/programs" class="inline-actions">
                        <input type="hidden" name="action" value="advisorReview">
                        <input type="hidden" name="programId" value="${selectedProgram.programId}">
                        <input type="text" name="advisorFeedback" class="form-control"
                               style="width:220px; padding:5px 8px; font-size:12px;"
                               placeholder="Advisor review comment / reason">
                        <button type="submit" name="decision" value="approve" class="btn btn-success btn-sm">
                            Advisor Approve
                        </button>
                        <button type="submit" name="decision" value="reject" class="btn btn-danger btn-sm">
                            Advisor Reject
                        </button>
                    </form>
                </div>
            </c:if>

            <div class="grid-equal">
                <!-- Sub-panel 1: Program-Level RBAC Scope Preview -->
                <div class="card" style="margin-bottom:0;">
                    <div class="card-header">
                        <h3>Program-Level RBAC Scope Preview</h3>
                        <span class="muted-text">Scoped strictly to <c:out value="${selectedGroup.groupId}"/></span>
                    </div>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th>Member</th>
                                <th>Program Role</th>
                                <th>Scoped Permissions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="ra" items="${selectedGroup.roleAssignments}">
                                <tr>
                                    <td>
                                        <strong><c:out value="${ra.memberName}"/></strong><br>
                                        <span class="muted-text"><c:out value="${ra.memberId}"/></span>
                                    </td>
                                    <td><span class="badge badge-role"><c:out value="${ra.programRole}"/></span></td>
                                    <td><c:out value="${ra.permissionScope}"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-body" style="border-top:1px solid var(--border-soft); background:var(--bg-subtle);">
                        <form method="post" action="${pageContext.request.contextPath}/uc/programs">
                            <input type="hidden" name="action" value="assignWorkspaceRole">
                            <input type="hidden" name="groupId" value="${selectedGroup.groupId}">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Assign Member</label>
                                    <select name="memberId" class="form-control">
                                        <c:forEach var="u" items="${users}">
                                            <option value="${u.userId}">
                                                <c:out value="${u.userId}"/> — <c:out value="${u.fullName}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label>Program Role Title</label>
                                    <input type="text" name="programRole" class="form-control"
                                           placeholder="e.g., Logistics & Venue Lead" required>
                                </div>
                            </div>
                            <div class="form-group">
                                <label>Workspace Permission Scope</label>
                                <input type="text" name="permissionScope" class="form-control"
                                       value="Task Checklist, Equipment & Venue Upload Scope">
                            </div>
                            <button type="submit" class="btn btn-outline btn-sm">
                                + Assign Scoped Program Role (Mock)
                            </button>
                        </form>
                    </div>
                </div>

                <!-- Sub-panel 2: Task & Progress Preview -->
                <div class="card" style="margin-bottom:0;">
                    <div class="card-header">
                        <h3>Workspace Tasks &amp; Progress (<c:out value="${selectedGroup.progressPercent}"/>%)</h3>
                    </div>
                    <div style="padding:12px 18px 0;">
                        <div class="progress-track">
                            <div class="progress-fill" style="width:${selectedGroup.progressPercent}%;"></div>
                        </div>
                    </div>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th>Task</th>
                                <th>Assigned Role</th>
                                <th>Due Date</th>
                                <th>Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="tsk" items="${selectedGroup.tasks}">
                                <tr>
                                    <td>
                                        <strong><c:out value="${tsk.taskTitle}"/></strong><br>
                                        <span class="muted-text"><c:out value="${tsk.taskId}"/></span>
                                    </td>
                                    <td><c:out value="${tsk.assignedRole}"/></td>
                                    <td><c:out value="${tsk.dueDate}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${tsk.status == 'Completed'}">
                                                <span class="badge badge-approved">Completed</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-pending"><c:out value="${tsk.status}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-body" style="border-top:1px solid var(--border-soft); background:var(--bg-subtle);">
                        <form method="post" action="${pageContext.request.contextPath}/uc/programs">
                            <input type="hidden" name="action" value="assignWorkspaceTask">
                            <input type="hidden" name="groupId" value="${selectedGroup.groupId}">
                            <div class="form-group">
                                <label>New Task Deliverable</label>
                                <input type="text" name="taskTitle" class="form-control"
                                       placeholder="e.g., Confirm HEPA Banner Printing & QR Check-in" required>
                            </div>
                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Assign to Role</label>
                                    <input type="text" name="assignedRole" class="form-control"
                                           value="Multimedia & Technical Lead">
                                </div>
                                <div class="form-group">
                                    <label>Due Date</label>
                                    <input type="date" name="dueDate" class="form-control" value="2026-11-10" required>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-outline btn-sm">
                                + Assign Task to Role (Mock)
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Sub-panel 3: Workspace Activity Updates & File/Photo Upload Placeholder -->
            <div class="card" style="margin-top:18px; margin-bottom:0;">
                <div class="card-header">
                    <h3>Workspace Updates &amp; File / Photo Attachments (Mock Feed)</h3>
                </div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/uc/programs" class="filter-bar" style="margin-bottom:14px;">
                        <input type="hidden" name="action" value="postWorkspaceUpdate">
                        <input type="hidden" name="groupId" value="${selectedGroup.groupId}">
                        <div class="form-group" style="flex:2;">
                            <label>Progress Update Note</label>
                            <input type="text" name="updateMessage" class="form-control"
                                   placeholder="Post committee update or milestone note..." required>
                        </div>
                        <div class="form-group" style="flex:1;">
                            <label>Attachment Filename (Dummy)</label>
                            <input type="text" name="attachmentName" class="form-control"
                                   placeholder="e.g., Venue_Setup_Photo.jpg">
                        </div>
                        <button type="submit" class="btn btn-primary">Post Update</button>
                    </form>

                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th>Timestamp</th>
                                <th>Posted By</th>
                                <th>Update Summary</th>
                                <th>Mock Attachment</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="upd" items="${selectedGroup.updates}">
                                <tr>
                                    <td class="muted-text"><c:out value="${upd.timestamp}"/></td>
                                    <td><strong><c:out value="${upd.author}"/></strong></td>
                                    <td><c:out value="${upd.message}"/></td>
                                    <td><span class="badge badge-neutral"><c:out value="${upd.attachmentName}"/></span></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </section>
</c:if>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
