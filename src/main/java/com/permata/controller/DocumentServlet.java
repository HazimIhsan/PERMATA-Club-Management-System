package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.DocumentRecord;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * UC-04 Controller: Manage Documentation & Proposals (/uc/docs).
 * Supports keyword/type/year search & filter, dummy proposal/document upload,
 * Advisor endorsement, and simulated view/download placeholders.
 */
public class DocumentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        DemoStore store = DemoStore.getInstance();

        String keyword = req.getParameter("q");
        String docType = req.getParameter("type");
        String year = req.getParameter("year");
        String previewId = req.getParameter("previewId");

        List<DocumentRecord> filteredDocs = store.searchDocuments(keyword, docType, year);
        DocumentRecord previewDoc = (previewId != null && !previewId.trim().isEmpty())
                ? store.findDocumentById(previewId.trim())
                : null;

        req.setAttribute("activeNav", "docs");
        req.setAttribute("pageTitle", "UC-04: Manage Documentation & Proposals");
        req.setAttribute("documents", filteredDocs);
        req.setAttribute("totalArchiveCount", store.getAllDocuments().size());
        req.setAttribute("filterKeyword", keyword != null ? keyword : "");
        req.setAttribute("filterType", docType != null ? docType : "ALL");
        req.setAttribute("filterYear", year != null ? year : "ALL");
        req.setAttribute("previewDoc", previewDoc);
        req.setAttribute("programs", store.getAllPrograms());

        req.getRequestDispatcher("/WEB-INF/views/docs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        String action = req.getParameter("action");

        if ("download".equalsIgnoreCase(action)) {
            String docId = req.getParameter("docId");
            DocumentRecord doc = store.findDocumentById(docId);
            String fileName = (doc != null) ? doc.getFileName() : "document.pdf";
            AuthFilter.setFlash(req, "info",
                    "Prototype dummy action: Simulated download triggered for '" + fileName
                            + "' (30% UI placeholder — no real binary storage attached).");
            resp.sendRedirect(req.getContextPath() + "/uc/docs");
            return;
        }

        if ("endorseDoc".equalsIgnoreCase(action)) {
            if (!currentUser.isAdvisor()) {
                AuthFilter.renderAccessDenied(
                        req,
                        resp,
                        "Club Advisor (CLUB_ADVISOR)",
                        "Endorsing club documents requires Club Advisor privileges."
                );
                return;
            }
            String docId = req.getParameter("docId");
            DocumentRecord doc = store.findDocumentById(docId);
            if (doc != null) {
                doc.setReviewStatus("Approved");
                AuthFilter.setFlash(req, "success",
                        "Document '" + doc.getTitle() + "' endorsed by Club Advisor (stub module).");
            }
            resp.sendRedirect(req.getContextPath() + "/uc/docs?previewId=" + safeId(docId));
            return;
        }

        // Default POST action: upload document/proposal
        if (!currentUser.isCanManageDocs()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "High Committee, Executive Committee (Exco), or Club Advisor",
                    "Uploading official club documentation requires Committee or Club Advisor privileges."
            );
            return;
        }

        String title = trimOrEmpty(req.getParameter("title"));
        String docType = trimOrEmpty(req.getParameter("docType"));
        String yearStr = trimOrEmpty(req.getParameter("year"));
        String programTitle = trimOrEmpty(req.getParameter("programTitle"));
        String fileName = trimOrEmpty(req.getParameter("fileName"));
        String summaryNotes = trimOrEmpty(req.getParameter("summaryNotes"));

        if (title.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Please enter a document or proposal title before uploading.");
            resp.sendRedirect(req.getContextPath() + "/uc/docs");
            return;
        }

        int year = 2026;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException ignored) {
        }

        DocumentRecord created = store.addDocument(
                title,
                docType.isEmpty() ? "Program Proposal" : docType,
                year,
                programTitle.isEmpty() ? "General Club Governance" : programTitle,
                fileName,
                summaryNotes.isEmpty() ? "Uploaded via documentation archive stub." : summaryNotes,
                currentUser
        );

        AuthFilter.setFlash(req, "success",
                "Prototype dummy action: '" + created.getFileName() + "' indexed as " + created.getDocId()
                        + " — Status: " + created.getReviewStatus() + " (mock).");
        resp.sendRedirect(req.getContextPath() + "/uc/docs?previewId=" + created.getDocId());
    }

    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }

    private static String safeId(String id) {
        return (id == null) ? "" : id.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
