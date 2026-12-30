package com.permata.controller;

import com.permata.dao.ProgramDao;
import com.permata.dao.ProgramGroupDao;
import com.permata.model.Program;
import com.permata.model.ProgramGroup;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Dedicated Club Advisor Proposal Review Controller (/uc/advisor-reviews).
 * Strictly restricted on the server to CLUB_ADVISOR (returns HTTP 403 + access-denied.jsp otherwise).
 * Allows the Club Advisor to inspect submitted program proposals and Approve or Reject them
 * (with optional rejection reason / remarks) persisted in permata_db via PreparedStatement + PRG.
 */
public class AdvisorReviewServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ProgramDao programDao = new ProgramDao();
    private final ProgramGroupDao programGroupDao = new ProgramGroupDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        if (currentUser == null || !currentUser.isClubAdvisor()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "Club Advisor (CLUB_ADVISOR)",
                    "Only the Club Advisor can access the dedicated Proposal Review & Approval module."
            );
            return;
        }

        String statusFilter = trimOrEmpty(req.getParameter("status"));
        if (statusFilter.isEmpty()) {
            statusFilter = "ALL";
        }
        String selectedProgramId = trimOrEmpty(req.getParameter("programId"));

        req.setAttribute("activeNav", "advisorReviews");
        req.setAttribute("pageTitle", "UC-02 (Advisor): Review Program Proposals — PERMATA Club Management System");
        req.setAttribute("filterStatus", statusFilter);

        try {
            List<Program> allCurrent = programDao.findProgramsForAdvisorReview("ALL");
            int pendingCount = 0;
            int approvedCount = 0;
            int rejectedCount = 0;
            for (Program p : allCurrent) {
                if ("Pending Advisor Approval".equalsIgnoreCase(p.getApprovalStatus())) {
                    pendingCount++;
                } else if ("Approved".equalsIgnoreCase(p.getApprovalStatus())) {
                    approvedCount++;
                } else if ("Rejected".equalsIgnoreCase(p.getApprovalStatus())) {
                    rejectedCount++;
                }
            }

            List<Program> filteredProposals = "ALL".equalsIgnoreCase(statusFilter)
                    ? allCurrent
                    : programDao.findProgramsForAdvisorReview(statusFilter);

            Program selectedProgram = null;
            if (!selectedProgramId.isEmpty()) {
                selectedProgram = programDao.findProgramById(selectedProgramId);
            }
            if (selectedProgram == null && !filteredProposals.isEmpty()) {
                selectedProgram = filteredProposals.get(0);
            }

            ProgramGroup linkedGroup = (selectedProgram != null)
                    ? programGroupDao.findProgramGroupWithDetails(selectedProgram.getProgramGroupId())
                    : null;

            req.setAttribute("proposals", filteredProposals);
            req.setAttribute("pendingCount", pendingCount);
            req.setAttribute("approvedCount", approvedCount);
            req.setAttribute("rejectedCount", rejectedCount);
            req.setAttribute("selectedProgram", selectedProgram);
            req.setAttribute("selectedGroup", linkedGroup);
            if (selectedProgram != null) {
                req.setAttribute("proposalHistory", programDao.findProposalHistoryForProgram(selectedProgram.getProgramId()));
            } else {
                req.setAttribute("proposalHistory", Collections.emptyList());
            }
        } catch (SQLException e) {
            getServletContext().log("Database error in AdvisorReviewServlet.doGet", e);
            req.setAttribute("flashType", "error");
            req.setAttribute("flashMessage", "Database error loading submitted proposals: " + e.getMessage());
            req.setAttribute("proposals", Collections.emptyList());
            req.setAttribute("proposalHistory", Collections.emptyList());
        }

        req.getRequestDispatcher("/WEB-INF/views/advisor-reviews.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        if (currentUser == null || !currentUser.isClubAdvisor()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "Club Advisor (CLUB_ADVISOR)",
                    "Unauthorized proposal decision blocked: Only the Club Advisor can approve or reject program proposals."
            );
            return;
        }

        String programId = safeId(req.getParameter("programId"));
        String decision = trimOrEmpty(req.getParameter("decision"));
        String remarks = trimOrEmpty(req.getParameter("rejectionReason"));

        if (programId.isEmpty() || (!"approve".equalsIgnoreCase(decision) && !"reject".equalsIgnoreCase(decision))) {
            AuthFilter.setFlash(req, "warning", "Invalid proposal ID or review decision.");
            resp.sendRedirect(req.getContextPath() + "/uc/advisor-reviews");
            return;
        }

        boolean approve = "approve".equalsIgnoreCase(decision);

        try {
            boolean updated = programDao.reviewProgramProposal(programId, approve, remarks, currentUser);
            if (updated) {
                AuthFilter.setFlash(
                        req,
                        approve ? "success" : "warning",
                        approve
                                ? "Proposal " + programId + " APPROVED by Club Advisor and opened for member registration."
                                : "Proposal " + programId + " REJECTED by Club Advisor (registration kept closed)."
                );
            } else {
                AuthFilter.setFlash(req, "warning", "Program proposal " + programId + " was not found.");
            }
        } catch (SQLException e) {
            getServletContext().log("Database error in AdvisorReviewServlet.doPost", e);
            AuthFilter.setFlash(req, "error", "Database error saving Advisor decision: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/uc/advisor-reviews?programId=" + programId);
    }

    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }

    private static String safeId(String id) {
        return (id == null) ? "" : id.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
