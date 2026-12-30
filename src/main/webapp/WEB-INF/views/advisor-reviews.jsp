<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-02 (Club Advisor): Review Program Proposals</h2>
        <p>Inspect submitted committee program proposals and record Approve or Reject decisions (with optional rejection reason) in <code>permata_db</code>.</p>
    </div>
    <span class="badge badge-role">Authorized Role: Club Advisor</span>
</div>

<!-- Proposal Review Metrics Strip -->
<section class="metrics-grid">
    <div class="metric-card">
        <div class="metric-label">Pending Advisor Review</div>
        <div class="metric-value"><c:out value="${pendingCount}"/></div>
        <div class="metric-sub">Awaiting approval before member registration opens</div>
    </div>
    <div class="metric-card">
        <div class="metric-label">Approved Proposals</div>
        <div class="metric-value"><c:out value="${approvedCount}"/></div>
        <div class="metric-sub">Endorsed &amp; eligible for UC-03 registration</div>
    </div>
    <div class="metric-card">
        <div class="metric-label">Rejected / Revision Required</div>
        <div class="metric-value"><c:out value="${rejectedCount}"/></div>
        <div class="metric-sub">Returned to Committee with review remarks</div>
    </div>
</section>

<!-- Filter Bar -->
<section class="card">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/uc/advisor-reviews" class="filter-bar">
            <div class="form-group" style="max-width:320px;">
                <label for="proposalStatusFilter">Filter Proposals by Status</label>
                <select id="proposalStatusFilter" name="status" class="form-control">
                    <option value="ALL" <c:if test="${filterStatus == 'ALL'}">selected</c:if>>All Current Proposals</option>
                    <option value="Pending Advisor Approval" <c:if test="${filterStatus == 'Pending Advisor Approval'}">selected</c:if>>
                        Pending Advisor Approval
                    </option>
                    <option value="Approved" <c:if test="${filterStatus == 'Approved'}">selected</c:if>>Approved</option>
                    <option value="Rejected" <c:if test="${filterStatus == 'Rejected'}">selected</c:if>>Rejected</option>
                </select>
            </div>
            <div class="inline-actions">
                <button type="submit" class="btn btn-primary">Filter Queue</button>
                <a href="${pageContext.request.contextPath}/uc/advisor-reviews" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>
</section>

<div class="grid-2col">
    <!-- Left Column: Submitted Proposals Queue -->
    <section class="card">
        <div class="card-header">
            <h3>Submitted Program Proposals</h3>
            <span class="muted-text">Click <strong>Inspect</strong> to review full proposal &amp; budget</span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Program Proposal</th>
                    <th>Schedule &amp; Venue</th>
                    <th>Budget / Cap</th>
                    <th>Decision Status</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty proposals}">
                        <tr>
                            <td colspan="5" class="muted-text" style="text-align:center; padding:20px;">
                                No program proposals match the selected filter.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="prog" items="${proposals}">
                            <tr class="<c:if test='${not empty selectedProgram and selectedProgram.programId == prog.programId}'>row-selected</c:if>">
                                <td>
                                    <strong><c:out value="${prog.title}"/></strong><br>
                                    <span class="muted-text">
                                        <c:out value="${prog.programId}"/> · Submitted by <c:out value="${prog.createdBy}"/>
                                    </span>
                                </td>
                                <td>
                                    <c:out value="${prog.date}"/><br>
                                    <span class="muted-text"><c:out value="${prog.venue}"/></span>
                                </td>
                                <td>
                                    <strong>RM <c:out value="${prog.formattedBudget}"/></strong><br>
                                    <span class="muted-text"><c:out value="${prog.capacity}"/> seats</span>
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
                                <td>
                                    <a href="${pageContext.request.contextPath}/uc/advisor-reviews?status=${filterStatus}&amp;programId=${prog.programId}"
                                       class="btn btn-outline btn-sm">Inspect</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Right Column: Proposal Detail Inspector & Approve / Reject Decision Form -->
    <c:if test="${not empty selectedProgram}">
        <div>
            <section class="card">
                <div class="card-header">
                    <h3>Proposal Inspection: <c:out value="${selectedProgram.programId}"/></h3>
                    <c:choose>
                        <c:when test="${selectedProgram.approvalStatus == 'Approved'}">
                            <span class="badge badge-approved">Approved</span>
                        </c:when>
                        <c:when test="${selectedProgram.approvalStatus == 'Rejected'}">
                            <span class="badge badge-rejected">Rejected</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-pending"><c:out value="${selectedProgram.approvalStatus}"/></span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="card-body">
                    <h3 style="margin:0 0 8px; font-size:18px; color:var(--umt-navy);">
                        <c:out value="${selectedProgram.title}"/>
                    </h3>
                    <p style="margin:0 0 14px; color:var(--text-secondary);">
                        <c:out value="${selectedProgram.objectives}"/>
                    </p>

                    <ul class="detail-list" style="margin-bottom:16px;">
                        <li>
                            <span class="muted-text">Submitted By</span>
                            <strong><c:out value="${selectedProgram.createdBy}"/></strong>
                        </li>
                        <li>
                            <span class="muted-text">Linked Workspace</span>
                            <strong>
                                <c:out value="${selectedProgram.programGroupId}"/>
                                <c:if test="${not empty selectedGroup and not empty selectedGroup.parentGroupId}">
                                    (Branched from <c:out value="${selectedGroup.parentGroupId}"/>)
                                </c:if>
                            </strong>
                        </li>
                        <li>
                            <span class="muted-text">Event Date &amp; Time</span>
                            <strong><c:out value="${selectedProgram.date}"/> · <c:out value="${selectedProgram.time}"/></strong>
                        </li>
                        <li>
                            <span class="muted-text">Venue</span>
                            <strong><c:out value="${selectedProgram.venue}"/></strong>
                        </li>
                        <li>
                            <span class="muted-text">Estimated Budget</span>
                            <strong>RM <c:out value="${selectedProgram.formattedBudget}"/></strong>
                        </li>
                        <li>
                            <span class="muted-text">Participant Capacity</span>
                            <strong><c:out value="${selectedProgram.capacity}"/> seats (Registered: <c:out value="${selectedProgram.registeredCount}"/>)</strong>
                        </li>
                        <li>
                            <span class="muted-text">Registration Status</span>
                            <strong><c:out value="${selectedProgram.openForRegistration ? 'Open to Members' : 'Closed (Requires Approval)'}"/></strong>
                        </li>
                        <li>
                            <span class="muted-text">Current Advisor Remarks</span>
                            <strong><c:out value="${not empty selectedProgram.advisorFeedback ? selectedProgram.advisorFeedback : 'N/A'}"/></strong>
                        </li>
                    </ul>

                    <form method="post" action="${pageContext.request.contextPath}/uc/advisor-reviews"
                          style="border-top:1px solid var(--border-soft); padding-top:14px;">
                        <input type="hidden" name="programId" value="${selectedProgram.programId}">

                        <div class="form-group">
                            <label for="rejectionReasonInput">Club Advisor Remarks / Rejection Reason (Optional)</label>
                            <textarea id="rejectionReasonInput" name="rejectionReason" class="form-control"
                                      placeholder="Provide endorsement notes or state optional rejection reason for committee revision..."></textarea>
                        </div>

                        <div class="form-grid">
                            <button type="submit" name="decision" value="approve" class="btn btn-success" style="width:100%;">
                                Approve &amp; Open Registration
                            </button>
                            <button type="submit" name="decision" value="reject" class="btn btn-danger" style="width:100%;">
                                Reject Proposal
                            </button>
                        </div>
                    </form>
                </div>
            </section>

            <!-- Proposal Review Audit History from program_proposals -->
            <section class="card">
                <div class="card-header">
                    <h3>Proposal Submission &amp; Decision History</h3>
                </div>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                        <tr>
                            <th>Submitted</th>
                            <th>Decision</th>
                            <th>Reviewer &amp; Remarks</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty proposalHistory}">
                                <tr>
                                    <td colspan="3" class="muted-text" style="text-align:center; padding:14px;">
                                        No proposal history entries recorded yet.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="ph" items="${proposalHistory}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${ph.submittedByName}"/></strong><br>
                                            <span class="muted-text"><c:out value="${ph.submittedAt}"/></span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${ph.decisionStatus == 'Approved'}">
                                                    <span class="badge badge-approved">Approved</span>
                                                </c:when>
                                                <c:when test="${ph.decisionStatus == 'Rejected'}">
                                                    <span class="badge badge-rejected">Rejected</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-pending"><c:out value="${ph.decisionStatus}"/></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty ph.reviewerName}">
                                                    <strong><c:out value="${ph.reviewerName}"/></strong>
                                                    <span class="muted-text">(<c:out value="${ph.reviewedAt}"/>)</span><br>
                                                    <span><c:out value="${ph.rejectionReason}"/></span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="muted-text">Awaiting Club Advisor review</span>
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
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
