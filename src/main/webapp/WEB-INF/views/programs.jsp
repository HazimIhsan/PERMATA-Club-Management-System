<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-02: Manage &amp; Monitor Programs</h2>
        <p>Create and edit program proposals, branch annual workspaces from past program groups, and manage workspace roles, tasks, and progress in <code>permata_db</code>.</p>
    </div>
    <span class="badge badge-role">Authorized Roles: High Committee · Executive Committee (Exco)</span>
</div>

<div class="grid-2col">
    <!-- Left Column: Program Group Workspaces + Year-to-Year Branching -->
    <div>
        <section class="card">
            <div class="card-header">
                <h3>Program Group Workspaces</h3>
                <span class="muted-text">Select any workspace to edit program details, tasks &amp; progress</span>
            </div>
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>Workspace / Edition</th>
                        <th>Branch Lineage</th>
                        <th>Progress</th>
                        <th>Status</th>
                        <th>Action</th>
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
                                    <c:when test="${not empty pg.parentGroupId}">
                                        <span class="badge badge-branch">parent: <c:out value="${pg.parentGroupId}"/></span>
                                    </c:when>
                                    <c:when test="${pg.editionYear < 2026}">
                                        <span class="badge badge-neutral">Past Reference Group</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-neutral">Root Program Group</span>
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
                                    <c:when test="${pg.workspaceStatus == 'Active Workspace'}">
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

        <!-- Annual Continuity Feature: Branch from a Past Program Group (parent_group_id) -->
        <section class="card">
            <div class="card-header">
                <h3>Annual Continuity: Branch from Past Program Group</h3>
                <span class="badge badge-branch">parent_group_id Link</span>
            </div>
            <div class="card-body">
                <p class="muted-text" style="margin-top:0;">
                    Creates a new Program Group workspace linked via <code>parent_group_id</code> to a prior edition and submits its new program proposal for Club Advisor review.
                </p>
                <form method="post" action="${pageContext.request.contextPath}/uc/programs">
                    <input type="hidden" name="action" value="branchPastEdition">
                    <div class="form-grid">
                        <div class="form-group">
                            <label for="priorGroupSelect">Parent Program Group *</label>
                            <select id="priorGroupSelect" name="priorGroupId" class="form-control" required>
                                <c:forEach var="pastPg" items="${pastProgramGroups}">
                                    <option value="${pastPg.groupId}">
                                        <c:out value="${pastPg.groupId}"/> (<c:out value="${pastPg.editionYear}"/>) — <c:out value="${pastPg.groupName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="newEditionTitleInput">New Branched Edition Title</label>
                            <input type="text" id="newEditionTitleInput" name="newEditionTitle" class="form-control"
                                   placeholder="e.g., PERMATA E-Sports & GameDev Cup 2026">
                        </div>
                    </div>
                    <div class="form-grid">
                        <div class="form-group">
                            <label for="branchDateInput">Target Event Date</label>
                            <input type="date" id="branchDateInput" name="branchDate" class="form-control" value="2026-12-18">
                        </div>
                        <div class="form-group">
                            <label for="branchVenueInput">Target Venue</label>
                            <input type="text" id="branchVenueInput" name="branchVenue" class="form-control"
                                   placeholder="Leave blank to inherit parent venue">
                        </div>
                    </div>
                    <div class="form-grid">
                        <div class="form-group">
                            <label for="branchBudgetInput">Estimated Budget (RM)</label>
                            <input type="number" step="0.01" min="0" id="branchBudgetInput" name="branchBudgetRm"
                                   class="form-control" placeholder="Leave blank to inherit parent budget">
                        </div>
                        <div class="form-group">
                            <label for="branchCapInput">Participant Capacity</label>
                            <input type="number" min="1" id="branchCapInput" name="branchCapacity"
                                   class="form-control" placeholder="Leave blank to inherit parent capacity">
                        </div>
                    </div>
                    <button type="submit" class="btn btn-navy">
                        Create Branched Workspace &amp; Submit Proposal
                    </button>
                </form>
            </div>
        </section>
    </div>

    <!-- Right Column: Create New Program Proposal Form -->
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
                        <label for="progTimeInput">Event Time</label>
                        <input type="text" id="progTimeInput" name="time" class="form-control" value="09:00 AM - 04:30 PM">
                    </div>
                </div>

                <div class="form-group">
                    <label for="progVenueInput">Venue *</label>
                    <input type="text" id="progVenueInput" name="venue" class="form-control"
                           placeholder="e.g., Computer Lab 2, FSKM UMT" required>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="progBudgetInput">Estimated Budget (RM) *</label>
                        <input type="number" step="0.01" min="0" id="progBudgetInput" name="budgetRm"
                               class="form-control" value="1500.00" required>
                    </div>
                    <div class="form-group">
                        <label for="progCapInput">Participant Capacity *</label>
                        <input type="number" min="1" id="progCapInput" name="capacity"
                               class="form-control" value="80" required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="repeatingSelect">Program Continuity Type</label>
                    <select id="repeatingSelect" name="repeatingAnnual" class="form-control"
                            onchange="togglePriorEditionSelect(this)">
                        <option value="no">New Program (Initialize root Program Group)</option>
                        <option value="yes">Repeating Annual Program (Link parent_group_id reference)</option>
                    </select>
                </div>

                <div class="form-group" id="priorEditionGroupWrap" style="display:none;">
                    <label for="createPriorRefSelect">Reference Parent Program Group</label>
                    <select id="createPriorRefSelect" name="priorProgramGroupId" class="form-control">
                        <c:forEach var="pastPg" items="${pastProgramGroups}">
                            <option value="${pastPg.groupId}">
                                <c:out value="${pastPg.groupId}"/> (<c:out value="${pastPg.editionYear}"/>) — <c:out value="${pastPg.groupName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="progObjInput">Objectives &amp; Scope Summary *</label>
                    <textarea id="progObjInput" name="objectives" class="form-control"
                              placeholder="State key learning outcomes, target students, and expected deliverables..."
                              required></textarea>
                </div>

                <button type="submit" class="btn btn-primary" style="width:100%;">
                    Submit Program Proposal for Club Advisor Approval
                </button>
            </form>
        </div>
    </section>
</div>

<!-- Selected Program Group Workspace Inspector (Edit Program + Lineage + Scoped Roles + Tasks/Progress + Updates) -->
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
                        Branch Lineage (<code>parent_group_id</code>): <strong><c:out value="${selectedGroup.branchedFromLabel}"/></strong>
                    </span>
                </c:if>
            </div>
            <div class="inline-actions">
                <span class="badge badge-role">Progress: <c:out value="${selectedGroup.progressPercent}"/>%</span>
            </div>
        </div>

        <div class="card-body">
            <!-- Linked Program Proposal Status Banner -->
            <c:if test="${not empty selectedProgram}">
                <div class="banner banner-info" style="flex-wrap:wrap;">
                    <div>
                        <strong>Program (<c:out value="${selectedProgram.programId}"/>) Approval Status:</strong>
                        <c:out value="${selectedProgram.approvalStatus}"/> ·
                        Member Registration:
                        <strong><c:out value="${selectedProgram.openForRegistration ? 'OPEN' : 'CLOSED'}"/></strong> ·
                        Registered: <strong><c:out value="${selectedProgram.registeredCount}"/> / <c:out value="${selectedProgram.capacity}"/></strong><br>
                        <span><strong>Club Advisor Remarks:</strong> <c:out value="${not empty selectedProgram.advisorFeedback ? selectedProgram.advisorFeedback : 'None recorded yet.'}"/></span>
                    </div>
                    <span class="badge badge-neutral">Reviewed by Club Advisor Role (/uc/advisor-reviews)</span>
                </div>
            </c:if>

            <!-- Parent Program Group Reference Card (if branched via parent_group_id) -->
            <c:if test="${not empty parentReferenceGroup}">
                <div class="banner" style="background:#faf5ff; border:1px solid #d8b4fe; color:#581c87; flex-wrap:wrap;">
                    <div>
                        <strong>Referenced Parent Workspace (<c:out value="${parentReferenceGroup.groupId}"/>):</strong>
                        <c:out value="${parentReferenceGroup.groupName}"/> ·
                        Edition <c:out value="${parentReferenceGroup.editionYear}"/> ·
                        Prior Lead: <c:out value="${parentReferenceGroup.leadDirector}"/>
                        <c:if test="${not empty parentReferenceGroup.updates}">
                            <br><span style="font-size:12.5px;">Latest Parent Handover Note:
                            "<c:out value="${parentReferenceGroup.updates[0].message}"/>"
                            (<c:out value="${parentReferenceGroup.updates[0].attachmentName}"/>)</span>
                        </c:if>
                    </div>
                    <a href="${pageContext.request.contextPath}/uc/programs?groupId=${parentReferenceGroup.groupId}#workspace-panel"
                       class="btn btn-outline btn-sm">Inspect Parent Group</a>
                </div>
            </c:if>

            <!-- Edit Selected Program Card -->
            <c:if test="${not empty selectedProgram}">
                <div class="card" id="edit-program-panel" style="margin-bottom:18px;">
                    <div class="card-header">
                        <h3>Edit Program Details (<c:out value="${selectedProgram.programId}"/>)</h3>
                        <c:choose>
                            <c:when test="${selectedProgram.approvalStatus == 'Approved'}">
                                <span class="badge badge-approved">Approved</span>
                            </c:when>
                            <c:when test="${selectedProgram.approvalStatus == 'Rejected'}">
                                <span class="badge badge-rejected">Rejected — Revise &amp; Resubmit Below</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-pending"><c:out value="${selectedProgram.approvalStatus}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/uc/programs">
                            <input type="hidden" name="action" value="updateProgram">
                            <input type="hidden" name="programId" value="${selectedProgram.programId}">
                            <input type="hidden" name="groupId" value="${selectedGroup.groupId}">

                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Program Title *</label>
                                    <input type="text" name="title" class="form-control"
                                           value="<c:out value='${selectedProgram.title}'/>" required>
                                </div>
                                <div class="form-group">
                                    <label>Venue *</label>
                                    <input type="text" name="venue" class="form-control"
                                           value="<c:out value='${selectedProgram.venue}'/>" required>
                                </div>
                            </div>

                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Event Date *</label>
                                    <input type="date" name="date" class="form-control"
                                           value="<c:out value='${selectedProgram.date}'/>" required>
                                </div>
                                <div class="form-group">
                                    <label>Event Time</label>
                                    <input type="text" name="time" class="form-control"
                                           value="<c:out value='${selectedProgram.time}'/>">
                                </div>
                            </div>

                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Estimated Budget (RM) *</label>
                                    <input type="number" step="0.01" min="0" name="budgetRm" class="form-control"
                                           value="<c:out value='${selectedProgram.formattedBudget}'/>" required>
                                </div>
                                <div class="form-group">
                                    <label>Participant Capacity * (Confirmed: <c:out value="${selectedProgram.registeredCount}"/>)</label>
                                    <input type="number" min="1" name="capacity" class="form-control"
                                           value="<c:out value='${selectedProgram.capacity}'/>" required>
                                </div>
                            </div>

                            <div class="form-group">
                                <label>Objectives &amp; Scope Summary *</label>
                                <textarea name="objectives" class="form-control" required><c:out value="${selectedProgram.objectives}"/></textarea>
                            </div>

                            <div class="form-grid">
                                <c:choose>
                                    <c:when test="${selectedProgram.approvalStatus == 'Approved'}">
                                        <div class="form-group">
                                            <label>Member Registration Window</label>
                                            <select name="registrationOpen" class="form-control">
                                                <option value="yes" <c:if test="${selectedProgram.registrationOpen}">selected</c:if>>
                                                    Open for Member Registration (UC-03)
                                                </option>
                                                <option value="no" <c:if test="${not selectedProgram.registrationOpen}">selected</c:if>>
                                                    Closed for Member Registration
                                                </option>
                                            </select>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="form-group">
                                            <label>Proposal Submission Action</label>
                                            <select name="resubmitToAdvisor" class="form-control">
                                                <option value="yes">Save &amp; Resubmit Proposal for Club Advisor Review</option>
                                                <option value="no">Save Draft Changes Only</option>
                                            </select>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                                <div class="form-group" style="display:flex; align-items:flex-end;">
                                    <button type="submit" class="btn btn-primary" style="width:100%;">
                                        Save Program Changes
                                    </button>
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
            </c:if>

            <div class="grid-equal">
                <!-- Sub-panel 1: Program-Level RBAC Role Assignments -->
                <div class="card" style="margin-bottom:0;">
                    <div class="card-header">
                        <h3>Workspace Committee Roles</h3>
                        <span class="muted-text">Scoped to <c:out value="${selectedGroup.groupId}"/></span>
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
                                    <label>Program Role Title *</label>
                                    <input type="text" name="programRole" class="form-control"
                                           placeholder="e.g., Logistics & Venue Lead" required>
                                </div>
                            </div>
                            <div class="form-group">
                                <label>Workspace Permission Scope</label>
                                <input type="text" name="permissionScope" class="form-control"
                                       value="Task Checklist, Equipment & Venue Logistics Scope">
                            </div>
                            <button type="submit" class="btn btn-outline btn-sm">
                                + Assign Scoped Program Role
                            </button>
                        </form>
                    </div>
                </div>

                <!-- Sub-panel 2: Workspace Tasks & Automatic Progress Recalculation -->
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
                                <th>Task Deliverable</th>
                                <th>Assigned Role</th>
                                <th>Due Date</th>
                                <th>Status / Update</th>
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
                                        <form method="post" action="${pageContext.request.contextPath}/uc/programs" class="inline-actions" style="margin:0;">
                                            <input type="hidden" name="action" value="updateTaskStatus">
                                            <input type="hidden" name="groupId" value="${selectedGroup.groupId}">
                                            <input type="hidden" name="taskId" value="${tsk.taskId}">
                                            <select name="status" class="form-control" style="width:122px; padding:4px 6px; font-size:12px;"
                                                    onchange="this.form.submit()">
                                                <option value="Pending" <c:if test="${tsk.status == 'Pending'}">selected</c:if>>Pending</option>
                                                <option value="In Progress" <c:if test="${tsk.status == 'In Progress'}">selected</c:if>>In Progress</option>
                                                <option value="Completed" <c:if test="${tsk.status == 'Completed'}">selected</c:if>>Completed</option>
                                            </select>
                                            <noscript>
                                                <button type="submit" class="btn btn-outline btn-sm">Update</button>
                                            </noscript>
                                        </form>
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
                                <label>New Task Deliverable *</label>
                                <input type="text" name="taskTitle" class="form-control"
                                       placeholder="e.g., Finalize Banner Printing & QR Check-in Sheet" required>
                            </div>
                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Assign to Role</label>
                                    <input type="text" name="assignedRole" class="form-control"
                                           value="Multimedia & Technical Lead">
                                </div>
                                <div class="form-group">
                                    <label>Due Date *</label>
                                    <input type="date" name="dueDate" class="form-control" value="2026-11-10" required>
                                </div>
                            </div>
                            <div class="form-group">
                                <label>Initial Status</label>
                                <select name="status" class="form-control">
                                    <option value="Pending">Pending (0%)</option>
                                    <option value="In Progress" selected>In Progress (50%)</option>
                                    <option value="Completed">Completed (100%)</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-outline btn-sm">
                                + Add Workspace Task &amp; Recalculate Progress
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Sub-panel 3: Workspace Activity Updates & Reference Attachments -->
            <div class="card" style="margin-top:18px; margin-bottom:0;">
                <div class="card-header">
                    <h3>Workspace Activity Updates &amp; Attachment References</h3>
                </div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/uc/programs" class="filter-bar" style="margin-bottom:14px;">
                        <input type="hidden" name="action" value="postWorkspaceUpdate">
                        <input type="hidden" name="groupId" value="${selectedGroup.groupId}">
                        <div class="form-group" style="flex:2;">
                            <label>Progress Update Note *</label>
                            <input type="text" name="updateMessage" class="form-control"
                                   placeholder="Post committee milestone or logistics update..." required>
                        </div>
                        <div class="form-group" style="flex:1;">
                            <label>Reference Attachment Name</label>
                            <input type="text" name="attachmentName" class="form-control"
                                   placeholder="e.g., Venue_Confirmation.pdf">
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
                                <th>Attachment Reference</th>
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
