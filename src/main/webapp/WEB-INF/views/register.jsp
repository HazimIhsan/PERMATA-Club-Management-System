<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-03: View &amp; Register for Program</h2>
        <p>Browse approved and open PERMATA programs from <code>permata_db</code>, inspect live seat availability, and reserve or cancel your registration safely.</p>
    </div>
    <span class="badge badge-role">Primary Actor: General Member</span>
</div>

<div class="grid-2col">
    <!-- Left Column: Approved & Open Programs List -->
    <section class="card">
        <div class="card-header">
            <h3>Approved &amp; Open PERMATA Programs</h3>
            <span class="muted-text">Only Club Advisor-approved &amp; open programs appear here</span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Program</th>
                    <th>Date &amp; Venue</th>
                    <th>Slot Availability</th>
                    <th>My Status</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty programs}">
                        <tr>
                            <td colspan="5" class="muted-text" style="text-align:center; padding:20px;">
                                No approved and open programs are currently available for registration.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="prog" items="${programs}">
                            <tr class="<c:if test='${not empty selectedProgram and selectedProgram.programId == prog.programId}'>row-selected</c:if>">
                                <td>
                                    <strong><c:out value="${prog.title}"/></strong><br>
                                    <span class="muted-text"><c:out value="${prog.programId}"/></span>
                                </td>
                                <td>
                                    <c:out value="${prog.date}"/><br>
                                    <span class="muted-text"><c:out value="${prog.venue}"/></span>
                                </td>
                                <td>
                                    <strong><c:out value="${prog.availableSlots}"/></strong> left
                                    <span class="muted-text">(<c:out value="${prog.registeredCount}"/>/<c:out value="${prog.capacity}"/>)</span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${registeredMap[prog.programId]}">
                                            <span class="badge badge-approved">Registered</span>
                                        </c:when>
                                        <c:when test="${prog.full}">
                                            <span class="badge badge-rejected">Full (0 Slots)</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-info" style="background:#e0f2fe;color:#0369a1;">Open</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/uc/register?programId=${prog.programId}"
                                       class="btn btn-outline btn-sm">Inspect &amp; Register</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Right Column: Selected Program Detail View & Transactional Register / Cancel -->
    <c:if test="${not empty selectedProgram}">
        <section class="card">
            <div class="card-header">
                <h3>Program Detail &amp; Slot Reservation</h3>
                <span class="badge badge-neutral"><c:out value="${selectedProgram.programId}"/></span>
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
                        <span class="muted-text">Event Date</span>
                        <strong><c:out value="${selectedProgram.date}"/></strong>
                    </li>
                    <li>
                        <span class="muted-text">Time</span>
                        <strong><c:out value="${selectedProgram.time}"/></strong>
                    </li>
                    <li>
                        <span class="muted-text">Venue</span>
                        <strong><c:out value="${selectedProgram.venue}"/></strong>
                    </li>
                    <li>
                        <span class="muted-text">Total Seat Capacity</span>
                        <strong><c:out value="${selectedProgram.capacity}"/> participants</strong>
                    </li>
                    <li>
                        <span class="muted-text">Confirmed Registrations</span>
                        <strong><c:out value="${selectedProgram.registeredCount}"/> confirmed</strong>
                    </li>
                    <li>
                        <span class="muted-text">Available Slots Remaining</span>
                        <strong>
                            <c:choose>
                                <c:when test="${selectedProgram.full}">
                                    <span class="badge badge-rejected">0 slots available (FULL)</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-approved"><c:out value="${selectedProgram.availableSlots}"/> slot(s) open</span>
                                </c:otherwise>
                            </c:choose>
                        </strong>
                    </li>
                </ul>

                <c:choose>
                    <c:when test="${selectedIsRegistered}">
                        <div class="banner banner-success">
                            <div>
                                <strong>Confirmed Registration:</strong>
                                <c:out value="${sessionScope.currentUser.fullName}"/> holds a reserved seat for this program.
                            </div>
                        </div>
                        <form method="post" action="${pageContext.request.contextPath}/uc/register">
                            <input type="hidden" name="programId" value="${selectedProgram.programId}">
                            <input type="hidden" name="action" value="cancel">
                            <button type="submit" class="btn btn-danger" style="width:100%;">
                                Cancel Registration &amp; Release Slot
                            </button>
                        </form>
                    </c:when>

                    <c:when test="${selectedProgram.full}">
                        <div class="banner banner-warning">
                            <div>
                                <strong>No Slots Available:</strong>
                                This program has reached 100% capacity (<c:out value="${selectedProgram.capacity}"/>/<c:out value="${selectedProgram.capacity}"/>).
                            </div>
                        </div>
                        <form method="post" action="${pageContext.request.contextPath}/uc/register">
                            <input type="hidden" name="programId" value="${selectedProgram.programId}">
                            <input type="hidden" name="action" value="register">
                            <button type="submit" class="btn btn-outline" style="width:100%;">
                                Attempt Registration (Verify Capacity Guard)
                            </button>
                        </form>
                    </c:when>

                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/uc/register">
                            <input type="hidden" name="programId" value="${selectedProgram.programId}">
                            <input type="hidden" name="action" value="register">
                            <button type="submit" class="btn btn-primary" style="width:100%; padding:10px 16px;">
                                Register for This Program
                            </button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </c:if>
</div>

<!-- Current User's Confirmed Registrations Table -->
<section class="card">
    <div class="card-header">
        <h3>My Confirmed Registrations (<c:out value="${sessionScope.currentUser.fullName}"/> · <c:out value="${sessionScope.currentUser.userId}"/>)</h3>
    </div>
    <div class="table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>Registration ID</th>
                <th>Program</th>
                <th>Schedule &amp; Venue</th>
                <th>Registered Timestamp</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:choose>
                <c:when test="${empty myRegistrations}">
                    <tr>
                        <td colspan="6" class="muted-text" style="text-align:center; padding:18px;">
                            No active program registrations found for <c:out value="${sessionScope.currentUser.fullName}"/>.
                            Select an open program above to reserve a seat.
                        </td>
                    </tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="reg" items="${myRegistrations}">
                        <tr>
                            <td><strong><c:out value="${reg.registrationId}"/></strong></td>
                            <td>
                                <strong><c:out value="${reg.programTitle}"/></strong><br>
                                <span class="muted-text"><c:out value="${reg.programId}"/></span>
                            </td>
                            <td>
                                <c:out value="${reg.eventDate}"/><br>
                                <span class="muted-text"><c:out value="${reg.venue}"/></span>
                            </td>
                            <td><c:out value="${reg.registeredAt}"/></td>
                            <td><span class="badge badge-approved"><c:out value="${reg.status}"/></span></td>
                            <td>
                                <form method="post" action="${pageContext.request.contextPath}/uc/register" style="margin:0;">
                                    <input type="hidden" name="programId" value="${reg.programId}">
                                    <input type="hidden" name="action" value="cancel">
                                    <button type="submit" class="btn btn-outline btn-sm">Cancel Registration</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            </tbody>
        </table>
    </div>
</section>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
