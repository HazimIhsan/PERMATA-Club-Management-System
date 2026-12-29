<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp"/>

<div class="page-header">
    <div>
        <h2>UC-04: Manage Documentation &amp; Proposals</h2>
        <p>Search multi-year club archives (Kertas Kerja, post-mortems, minutes) and upload new proposals for Advisor endorsement.</p>
    </div>
    <span class="badge badge-role">Actors: Exco · High Committee · UMT Club Advisor</span>
</div>

<!-- Search & Filter Bar (GET /uc/docs) -->
<section class="card">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/uc/docs" class="filter-bar">
            <div class="form-group" style="flex:2;">
                <label for="docKeywordInput">Keyword (Title, Program, Doc ID, File, Author)</label>
                <input type="text" id="docKeywordInput" name="q" class="form-control"
                       value="<c:out value='${filterKeyword}'/>"
                       placeholder="e.g., TechFest, Kertas Kerja, Kenyir, Post-Mortem...">
            </div>

            <div class="form-group">
                <label for="docTypeFilter">Document Category</label>
                <select id="docTypeFilter" name="type" class="form-control">
                    <option value="ALL" <c:if test="${filterType == 'ALL'}">selected</c:if>>All Document Types</option>
                    <option value="Proposal (Kertas Kerja)" <c:if test="${filterType == 'Proposal (Kertas Kerja)'}">selected</c:if>>
                        Proposal (Kertas Kerja)
                    </option>
                    <option value="Post-Mortem Report" <c:if test="${filterType == 'Post-Mortem Report'}">selected</c:if>>
                        Post-Mortem Report
                    </option>
                    <option value="Meeting Minutes" <c:if test="${filterType == 'Meeting Minutes'}">selected</c:if>>
                        Meeting Minutes
                    </option>
                    <option value="Official Letter" <c:if test="${filterType == 'Official Letter'}">selected</c:if>>
                        Official Letter
                    </option>
                    <option value="Financial Statement" <c:if test="${filterType == 'Financial Statement'}">selected</c:if>>
                        Financial Statement
                    </option>
                </select>
            </div>

            <div class="form-group" style="max-width:160px;">
                <label for="docYearFilter">Academic Year</label>
                <select id="docYearFilter" name="year" class="form-control">
                    <option value="ALL" <c:if test="${filterYear == 'ALL'}">selected</c:if>>All Years</option>
                    <option value="2026" <c:if test="${filterYear == '2026'}">selected</c:if>>2026</option>
                    <option value="2025" <c:if test="${filterYear == '2025'}">selected</c:if>>2025</option>
                    <option value="2024" <c:if test="${filterYear == '2024'}">selected</c:if>>2024</option>
                </select>
            </div>

            <div class="inline-actions">
                <button type="submit" class="btn btn-primary">Search / Filter</button>
                <a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>
</section>

<!-- Optional In-Page Document Preview Card when "View" is clicked -->
<c:if test="${not empty previewDoc}">
    <section class="card" style="border-color:var(--umt-ocean);">
        <div class="card-header" style="background:var(--umt-teal-soft);">
            <h3>
                Document Metadata Preview: <c:out value="${previewDoc.title}"/> (<c:out value="${previewDoc.docId}"/>)
            </h3>
            <a href="${pageContext.request.contextPath}/uc/docs" class="btn btn-outline btn-sm">Close Preview</a>
        </div>
        <div class="card-body">
            <div class="grid-equal">
                <ul class="detail-list">
                    <li><span class="muted-text">File Placeholder</span><strong><c:out value="${previewDoc.fileName}"/> (<c:out value="${previewDoc.fileSize}"/>)</strong></li>
                    <li><span class="muted-text">Category &amp; Year</span><strong><c:out value="${previewDoc.docType}"/> · <c:out value="${previewDoc.year}"/></strong></li>
                    <li><span class="muted-text">Linked Program</span><strong><c:out value="${previewDoc.programTitle}"/></strong></li>
                    <li><span class="muted-text">Uploaded By</span><strong><c:out value="${previewDoc.uploadedBy}"/> on <c:out value="${previewDoc.uploadedDate}"/></strong></li>
                </ul>
                <div>
                    <p style="margin-top:0;">
                        <strong>Executive Summary / Notes:</strong><br>
                        <c:out value="${previewDoc.summaryNotes}"/>
                    </p>
                    <div class="inline-actions">
                        <form method="post" action="${pageContext.request.contextPath}/uc/docs" style="margin:0;">
                            <input type="hidden" name="action" value="download">
                            <input type="hidden" name="docId" value="${previewDoc.docId}">
                            <button type="submit" class="btn btn-primary btn-sm">Download Placeholder File</button>
                        </form>
                        <c:if test="${previewDoc.reviewStatus != 'Approved' and previewDoc.reviewStatus != 'Archived'}">
                            <form method="post" action="${pageContext.request.contextPath}/uc/docs" style="margin:0;">
                                <input type="hidden" name="action" value="endorseDoc">
                                <input type="hidden" name="docId" value="${previewDoc.docId}">
                                <button type="submit" class="btn btn-success btn-sm">Advisor Endorse Proposal</button>
                            </form>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </section>
</c:if>

<div class="grid-2col">
    <!-- Left Column: Repository Table -->
    <section class="card">
        <div class="card-header">
            <h3>Club Documentation Archive</h3>
            <span class="muted-text">Showing <c:out value="${fn:length(documents)}"/> of <c:out value="${totalArchiveCount}"/> record(s)</span>
        </div>
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                <tr>
                    <th>Doc ID &amp; Title</th>
                    <th>Type &amp; Year</th>
                    <th>File Info</th>
                    <th>Status</th>
                    <th>View / Download</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty documents}">
                        <tr>
                            <td colspan="5" class="muted-text" style="text-align:center; padding:20px;">
                                No documents match your current search/filter criteria.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="doc" items="${documents}">
                            <tr class="<c:if test='${not empty previewDoc and previewDoc.docId == doc.docId}'>row-selected</c:if>">
                                <td>
                                    <strong><c:out value="${doc.title}"/></strong><br>
                                    <span class="muted-text"><c:out value="${doc.docId}"/> · <c:out value="${doc.programTitle}"/></span>
                                </td>
                                <td>
                                    <c:out value="${doc.docType}"/><br>
                                    <span class="muted-text">Year <c:out value="${doc.year}"/></span>
                                </td>
                                <td>
                                    <code><c:out value="${doc.fileName}"/></code><br>
                                    <span class="muted-text"><c:out value="${doc.fileSize}"/> · <c:out value="${doc.uploadedBy}"/></span>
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
                                <td>
                                    <div class="inline-actions">
                                        <a href="${pageContext.request.contextPath}/uc/docs?previewId=${doc.docId}"
                                           class="btn btn-outline btn-sm">View</a>
                                        <form method="post" action="${pageContext.request.contextPath}/uc/docs" style="margin:0;">
                                            <input type="hidden" name="action" value="download">
                                            <input type="hidden" name="docId" value="${doc.docId}">
                                            <button type="submit" class="btn btn-outline btn-sm">Download</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </section>

    <!-- Right Column: Dummy Upload Form -->
    <section class="card">
        <div class="card-header">
            <h3>Upload Proposal / Club Document</h3>
            <span class="badge badge-pending">30% Mock Upload</span>
        </div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/uc/docs">
                <input type="hidden" name="action" value="upload">

                <div class="form-group">
                    <label for="uploadTitleInput">Document / Proposal Title *</label>
                    <input type="text" id="uploadTitleInput" name="title" class="form-control"
                           placeholder="e.g., Kertas Kerja Bengkel Git & Linux 2026" required>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label for="uploadTypeSelect">Document Type</label>
                        <select id="uploadTypeSelect" name="docType" class="form-control">
                            <option value="Proposal (Kertas Kerja)">Proposal (Kertas Kerja)</option>
                            <option value="Post-Mortem Report">Post-Mortem Report</option>
                            <option value="Meeting Minutes">Meeting Minutes</option>
                            <option value="Official Letter">Official Letter</option>
                            <option value="Financial Statement">Financial Statement</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="uploadYearSelect">Academic Year</label>
                        <select id="uploadYearSelect" name="year" class="form-control">
                            <option value="2026">2026</option>
                            <option value="2025">2025</option>
                            <option value="2024">2024</option>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="uploadProgSelect">Associated Program / Governance Scope</label>
                    <select id="uploadProgSelect" name="programTitle" class="form-control">
                        <option value="General Club Governance">General Club Governance</option>
                        <c:forEach var="p" items="${programs}">
                            <option value="${p.title}"><c:out value="${p.title}"/></option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="mockFilePicker">Select Local File (Simulated Metadata Capture)</label>
                    <input type="file" id="mockFilePicker" class="form-control"
                           onchange="if(this.files && this.files[0]) document.getElementById('uploadFileNameInput').value = this.files[0].name;">
                </div>

                <div class="form-group">
                    <label for="uploadFileNameInput">Recorded Archive Filename</label>
                    <input type="text" id="uploadFileNameInput" name="fileName" class="form-control"
                           placeholder="e.g., Kertas_Kerja_Git_Workshop_2026.pdf">
                </div>

                <div class="form-group">
                    <label for="uploadNotesInput">Summary / Handover Notes</label>
                    <textarea id="uploadNotesInput" name="summaryNotes" class="form-control"
                              placeholder="Key context for Club Advisor or next-year incoming Exco..."></textarea>
                </div>

                <button type="submit" class="btn btn-primary" style="width:100%;">
                    Upload &amp; Index Document (Mock Confirmation)
                </button>
            </form>
        </div>
    </section>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>
