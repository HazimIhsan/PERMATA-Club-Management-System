<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-05: Manage Sponsorship Directory (CRM)</h2>
        <p>Maintain corporate &amp; local Kuala Nerus sponsor contacts, track relationship statuses, and preserve partner history across committee handovers.</p>
    </div>
    <span class="badge badge-role">Actors: Executive Committee (Exco) · High Committee</span>
</div>

<!-- CRM Quick Metrics Strip -->
<section class="metrics-grid">
    <div class="metric-card">
        <div class="metric-label">Total CRM Partners</div>
        <div class="metric-value"><c:out value="${totalSponsorCount}"/></div>
        <div class="metric-sub">Corporate, agency &amp; local F&amp;B sponsors</div>
    </div>
    <div class="metric-card">
        <div class="metric-label">Confirmed / Active Partners</div>
        <div class="metric-value"><c:out value="${confirmedPartnerCount}"/></div>
        <div class="metric-sub">Engaged for current 2026 academic calendar</div>
    </div>
    <div class="metric-card">
        <div class="metric-label">Tracked Sponsorship Value</div>
        <div class="metric-value">RM <c:out value="${totalContributionRm}"/></div>
        <div class="metric-sub">Combined cash &amp; in-kind valuation (mock)</div>
    </div>
</section>

<!-- Search, Filter & Sort Controls (GET /uc/sponsors) -->
<section class="card">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/uc/sponsors" class="filter-bar">
            <div class="form-group" style="flex:2;">
                <label for="crmSearchInput">Search Company, Industry, PIC, Tier or Program</label>
                <input type="text" id="crmSearchInput" name="q" class="form-control"
                       value="<c:out value='${filterKeyword}'/>"
                       placeholder="e.g., Petronas, Cloud, Kuala Nerus, Platinum...">
            </div>

            <div class="form-group">
                <label for="crmStatusSelect">Relationship Status</label>
                <select id="crmStatusSelect" name="status" class="form-control">
                    <option value="ALL" <c:if test="${filterStatus == 'ALL'}">selected</c:if>>All CRM Statuses</option>
                    <option value="Confirmed" <c:if test="${filterStatus == 'Confirmed'}">selected</c:if>>Confirmed</option>
                    <option value="Active Partner" <c:if test="${filterStatus == 'Active Partner'}">selected</c:if>>Active Partner</option>
                    <option value="Contacted" <c:if test="${filterStatus == 'Contacted'}">selected</c:if>>Contacted</option>
                    <option value="Prospective" <c:if test="${filterStatus == 'Prospective'}">selected</c:if>>Prospective</option>
                    <option value="Past Sponsor" <c:if test="${filterStatus == 'Past Sponsor'}">selected</c:if>>Past Sponsor</option>
                </select>
            </div>

            <div class="form-group">
                <label for="crmSortSelect">Sort Directory By</label>
                <select id="crmSortSelect" name="sort" class="form-control">
                    <option value="name" <c:if test="${sortBy == 'name'}">selected</c:if>>Company Name (A &ndash; Z)</option>
                    <option value="amount_desc" <c:if test="${sortBy == 'amount_desc'}">selected</c:if>>Contribution Value (High &ndash; Low)</option>
                    <option value="tier" <c:if test="${sortBy == 'tier'}">selected</c:if>>Sponsorship Tier (Platinum First)</option>
                    <option value="recent" <c:if test="${sortBy == 'recent'}">selected</c:if>>Last Contacted (Newest)</option>
                </select>
            </div>

            <div class="inline-actions">
                <button type="submit" class="btn btn-primary">Apply</button>
                <a href="${pageContext.request.contextPath}/uc/sponsors" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>
</section>

<div class="grid-2col">
    <!-- Left Column: CRM Sponsor Table -->
    <section class="card">
        <div class="card-header">
            <h3>PERMATA Sponsorship CRM Directory</h3>
            <span class="muted-text">Click <strong>Edit</strong> to load a partner into the CRM update form</span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Organization &amp; Tier</th>
                    <th>Contact Person (PIC)</th>
                    <th>Value &amp; Deliverables</th>
                    <th>Status &amp; Program</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty sponsors}">
                        <tr>
                            <td colspan="5" class="muted-text" style="text-align:center; padding:20px;">
                                No sponsor records match the selected filter.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="sp" items="${sponsors}">
                            <tr class="<c:if test='${not empty editingSponsor and editingSponsor.sponsorId == sp.sponsorId}'>row-selected</c:if>">
                                <td>
                                    <strong><c:out value="${sp.companyName}"/></strong><br>
                                    <span class="muted-text"><c:out value="${sp.sponsorId}"/> · <c:out value="${sp.industry}"/></span><br>
                                    <span class="badge badge-role" style="margin-top:3px;"><c:out value="${sp.tier}"/> Tier</span>
                                </td>
                                <td>
                                    <strong><c:out value="${sp.contactPerson}"/></strong><br>
                                    <span class="muted-text"><c:out value="${sp.contactEmail}"/></span><br>
                                    <span class="muted-text"><c:out value="${sp.contactPhone}"/></span>
                                </td>
                                <td>
                                    <strong>RM <c:out value="${sp.contributionRm}"/></strong><br>
                                    <span class="muted-text"><c:out value="${sp.contributionNotes}"/></span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${sp.status == 'Confirmed' or sp.status == 'Active Partner'}">
                                            <span class="badge badge-approved"><c:out value="${sp.status}"/></span>
                                        </c:when>
                                        <c:when test="${sp.status == 'Past Sponsor'}">
                                            <span class="badge badge-neutral">Past Sponsor</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-pending"><c:out value="${sp.status}"/></span>
                                        </c:otherwise>
                                    </c:choose>
                                    <div class="muted-text" style="margin-top:4px;">
                                        <c:out value="${sp.linkedProgram}"/><br>
                                        Last contact: <c:out value="${sp.lastContacted}"/>
                                    </div>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/uc/sponsors?editId=${sp.sponsorId}"
                                       class="btn btn-outline btn-sm">Edit</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Right Column: Add / Update Sponsor Dummy Form -->
    <section class="card">
        <div class="card-header">
            <h3>
                <c:choose>
                    <c:when test="${not empty editingSponsor}">
                        Update Sponsor (<c:out value="${editingSponsor.sponsorId}"/>)
                    </c:when>
                    <c:otherwise>
                        Add New Sponsor to CRM
                    </c:otherwise>
                </c:choose>
            </h3>
            <c:if test="${not empty editingSponsor}">
                <a href="${pageContext.request.contextPath}/uc/sponsors" class="btn btn-outline btn-sm">+ New Record</a>
            </c:if>
        </div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/uc/sponsors">
                <input type="hidden" name="sponsorId" value="${not empty editingSponsor ? editingSponsor.sponsorId : ''}">

                <div class="form-group">
                    <label for="spCompanyInput">Company / Organization Name *</label>
                    <input type="text" id="spCompanyInput" name="companyName" class="form-control"
                           value="<c:out value='${editingSponsor.companyName}'/>"
                           placeholder="e.g., Telekom Malaysia / Local Tech Partner" required>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="spIndustryInput">Industry Sector</label>
                        <input type="text" id="spIndustryInput" name="industry" class="form-control"
                               value="<c:out value='${not empty editingSponsor ? editingSponsor.industry : "Software & Cloud IT"}'/>">
                    </div>

                    <div class="form-group">
                        <label for="spTierSelect">Sponsorship Tier</label>
                        <select id="spTierSelect" name="tier" class="form-control">
                            <option value="Platinum" <c:if test="${editingSponsor.tier == 'Platinum'}">selected</c:if>>Platinum</option>
                            <option value="Gold" <c:if test="${editingSponsor.tier == 'Gold'}">selected</c:if>>Gold</option>
                            <option value="Silver" <c:if test="${editingSponsor.tier == 'Silver'}">selected</c:if>>Silver</option>
                            <option value="In-Kind" <c:if test="${editingSponsor.tier == 'In-Kind'}">selected</c:if>>In-Kind</option>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="spPicInput">Person-In-Charge (PIC) Full Name *</label>
                    <input type="text" id="spPicInput" name="contactPerson" class="form-control"
                           value="<c:out value='${editingSponsor.contactPerson}'/>"
                           placeholder="e.g., Encik Faizul Azmi" required>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="spEmailInput">Contact Email</label>
                        <input type="email" id="spEmailInput" name="contactEmail" class="form-control"
                               value="<c:out value='${editingSponsor.contactEmail}'/>"
                               placeholder="csr@company.mock.my">
                    </div>
                    <div class="form-group">
                        <label for="spPhoneInput">Contact Phone</label>
                        <input type="text" id="spPhoneInput" name="contactPhone" class="form-control"
                               value="<c:out value='${editingSponsor.contactPhone}'/>"
                               placeholder="+609-668-0000">
                    </div>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="spAmountInput">Contribution Value (RM)</label>
                        <input type="number" step="0.01" min="0" id="spAmountInput" name="contributionRm"
                               class="form-control"
                               value="<c:out value='${not empty editingSponsor ? editingSponsor.contributionRm : "1000.00"}'/>">
                    </div>
                    <div class="form-group">
                        <label for="spStatusSelect">Relationship Status</label>
                        <select id="spStatusSelect" name="status" class="form-control">
                            <option value="Prospective" <c:if test="${editingSponsor.status == 'Prospective'}">selected</c:if>>Prospective</option>
                            <option value="Contacted" <c:if test="${editingSponsor.status == 'Contacted'}">selected</c:if>>Contacted</option>
                            <option value="Confirmed" <c:if test="${editingSponsor.status == 'Confirmed'}">selected</c:if>>Confirmed</option>
                            <option value="Active Partner" <c:if test="${editingSponsor.status == 'Active Partner'}">selected</c:if>>Active Partner</option>
                            <option value="Past Sponsor" <c:if test="${editingSponsor.status == 'Past Sponsor'}">selected</c:if>>Past Sponsor</option>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="spProgSelect">Target / Linked PERMATA Program</label>
                    <select id="spProgSelect" name="linkedProgram" class="form-control">
                        <c:forEach var="p" items="${programs}">
                            <option value="${p.title}" <c:if test="${editingSponsor.linkedProgram == p.title}">selected</c:if>>
                                <c:out value="${p.title}"/>
                            </option>
                        </c:forEach>
                        <option value="General Annual Club Partnership">General Annual Club Partnership</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="spNotesInput">Deliverables &amp; Handover Notes</label>
                    <textarea id="spNotesInput" name="contributionNotes" class="form-control"
                              placeholder="e.g., Cash sponsorship + tech talk speaker + merchandise coupons..."><c:out value="${editingSponsor.contributionNotes}"/></textarea>
                </div>

                <button type="submit" class="btn btn-primary" style="width:100%;">
                    <c:choose>
                        <c:when test="${not empty editingSponsor}">Save Updated CRM Record (Mock)</c:when>
                        <c:otherwise>Add Sponsor to CRM Directory (Mock)</c:otherwise>
                    </c:choose>
                </button>
            </form>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
