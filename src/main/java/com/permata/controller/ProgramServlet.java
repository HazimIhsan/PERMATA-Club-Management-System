package com.permata.controller;

import com.permata.dao.ProgramDao;
import com.permata.dao.ProgramGroupDao;
import com.permata.dao.UserDao;
import com.permata.model.Program;
import com.permata.model.ProgramGroup;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

/**
 * UC-02 Controller (Committee Perspective): Manage & Monitor Programs (/uc/programs).
 * Strictly restricted on the server to HIGH_COMMITTEE and COMMITTEE/EXCO roles
 * (returns HTTP 403 + /WEB-INF/views/access-denied.jsp for other roles).
 * Supports Program creation, editing, Program Group workspaces, task/progress recalculation,
 * and year-to-year branching from a past program group (parent_group_id) via PreparedStatement + PRG.
 */
public class ProgramServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ProgramDao programDao = new ProgramDao();
    private final ProgramGroupDao programGroupDao = new ProgramGroupDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        if (currentUser == null || !currentUser.isCanManagePrograms()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "High Committee (HIGH_COMMITTEE) or Executive Committee (COMMITTEE / EXCO)",
                    "Only High Committee and Executive Committee officers may create, edit, branch, or manage Program workspaces."
            );
            return;
        }

        req.setAttribute("activeNav", "programs");
        req.setAttribute("pageTitle", "UC-02: Manage & Monitor Programs — PERMATA Club Management System");

        try {
            List<Program> programs = programDao.findAllPrograms();
            List<ProgramGroup> groups = programGroupDao.findAllProgramGroups();
            List<ProgramGroup> branchableGroups = programGroupDao.findBranchableProgramGroups();

            String requestedGroupId = trimOrEmpty(req.getParameter("groupId"));
            ProgramGroup selectedGroup = null;
            if (!requestedGroupId.isEmpty()) {
                selectedGroup = programGroupDao.findProgramGroupWithDetails(requestedGroupId);
            }
            if (selectedGroup == null && !groups.isEmpty()) {
                // Default to first active 2026 workspace if present
                String defaultGroupId = groups.get(0).getGroupId();
                for (ProgramGroup g : groups) {
                    if ("PG-2026-01".equalsIgnoreCase(g.getGroupId())) {
                        defaultGroupId = g.getGroupId();
                        break;
                    }
                }
                selectedGroup = programGroupDao.findProgramGroupWithDetails(defaultGroupId);
            }

            Program selectedProgram = (selectedGroup != null)
                    ? programDao.findProgramByGroupId(selectedGroup.getGroupId())
                    : null;

            ProgramGroup parentReferenceGroup = null;
            if (selectedGroup != null && selectedGroup.getParentGroupId() != null
                    && !selectedGroup.getParentGroupId().trim().isEmpty()) {
                parentReferenceGroup = programGroupDao.findProgramGroupWithDetails(selectedGroup.getParentGroupId());
            }

            req.setAttribute("programs", programs);
            req.setAttribute("programGroups", groups);
            req.setAttribute("pastProgramGroups", branchableGroups);
            req.setAttribute("selectedGroup", selectedGroup);
            req.setAttribute("selectedProgram", selectedProgram);
            req.setAttribute("parentReferenceGroup", parentReferenceGroup);
            req.setAttribute("users", userDao.findAllActiveUsers());
            if (selectedProgram != null) {
                req.setAttribute("proposalHistory", programDao.findProposalHistoryForProgram(selectedProgram.getProgramId()));
            } else {
                req.setAttribute("proposalHistory", Collections.emptyList());
            }
        } catch (SQLException e) {
            getServletContext().log("Database error in ProgramServlet.doGet", e);
            req.setAttribute("flashType", "error");
            req.setAttribute("flashMessage", "Database error loading programs and workspaces: " + e.getMessage());
            req.setAttribute("programs", Collections.emptyList());
            req.setAttribute("programGroups", Collections.emptyList());
            req.setAttribute("pastProgramGroups", Collections.emptyList());
            req.setAttribute("users", Collections.emptyList());
        }

        req.getRequestDispatcher("/WEB-INF/views/programs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        if (currentUser == null || !currentUser.isCanManagePrograms()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "High Committee (HIGH_COMMITTEE) or Executive Committee (COMMITTEE / EXCO)",
                    "Unauthorized modification attempt blocked: Only High Committee and Executive Committee officers may modify programs or workspaces."
            );
            return;
        }

        String action = trimOrEmpty(req.getParameter("action"));
        if (action.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        try {
            switch (action) {
                case "createProgram":
                    handleCreateProgram(req, resp, currentUser);
                    break;
                case "updateProgram":
                    handleUpdateProgram(req, resp, currentUser);
                    break;
                case "branchPastEdition":
                    handleBranchPastEdition(req, resp, currentUser);
                    break;
                case "assignWorkspaceRole":
                    handleAssignWorkspaceRole(req, resp);
                    break;
                case "assignWorkspaceTask":
                    handleAssignWorkspaceTask(req, resp);
                    break;
                case "updateTaskStatus":
                    handleUpdateTaskStatus(req, resp);
                    break;
                case "postWorkspaceUpdate":
                    handlePostWorkspaceUpdate(req, resp, currentUser);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/uc/programs");
                    break;
            }
        } catch (SQLException e) {
            getServletContext().log("Database error in ProgramServlet.doPost (" + action + ")", e);
            AuthFilter.setFlash(req, "error", "Database operation failed: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
        }
    }

    private void handleCreateProgram(HttpServletRequest req, HttpServletResponse resp, User currentUser)
            throws IOException, SQLException {

        String title = trimOrEmpty(req.getParameter("title"));
        String dateStr = trimOrEmpty(req.getParameter("date"));
        String time = trimOrEmpty(req.getParameter("time"));
        String venue = trimOrEmpty(req.getParameter("venue"));
        String objectives = trimOrEmpty(req.getParameter("objectives"));
        String budgetStr = trimOrEmpty(req.getParameter("budgetRm"));
        String capacityStr = trimOrEmpty(req.getParameter("capacity"));
        boolean repeating = "yes".equalsIgnoreCase(req.getParameter("repeatingAnnual"));
        String priorGroupId = trimOrEmpty(req.getParameter("priorProgramGroupId"));

        String validationError = validateProgramFields(title, dateStr, venue, objectives, budgetStr, capacityStr);
        if (validationError != null) {
            AuthFilter.setFlash(req, "warning", validationError);
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        LocalDate eventDate = LocalDate.parse(dateStr);
        double budget = Double.parseDouble(budgetStr);
        int capacity = Integer.parseInt(capacityStr);

        Program created = programDao.createProgramProposal(
                title, eventDate, time, venue, objectives, budget, capacity,
                repeating, repeating ? priorGroupId : null, currentUser
        );
        AuthFilter.setFlash(req, "success",
                "Program proposal '" + created.getTitle() + "' (" + created.getProgramId()
                        + ") created in permata_db and submitted for Club Advisor review. Workspace "
                        + created.getProgramGroupId() + " initialized.");
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(created.getProgramGroupId()));
    }

    private void handleUpdateProgram(HttpServletRequest req, HttpServletResponse resp, User currentUser)
            throws IOException, SQLException {

        String programId = safeId(req.getParameter("programId"));
        String groupId = safeId(req.getParameter("groupId"));
        String title = trimOrEmpty(req.getParameter("title"));
        String dateStr = trimOrEmpty(req.getParameter("date"));
        String time = trimOrEmpty(req.getParameter("time"));
        String venue = trimOrEmpty(req.getParameter("venue"));
        String objectives = trimOrEmpty(req.getParameter("objectives"));
        String budgetStr = trimOrEmpty(req.getParameter("budgetRm"));
        String capacityStr = trimOrEmpty(req.getParameter("capacity"));
        boolean registrationOpen = "yes".equalsIgnoreCase(req.getParameter("registrationOpen"));
        boolean resubmitToAdvisor = "yes".equalsIgnoreCase(req.getParameter("resubmitToAdvisor"));

        if (programId.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Missing program identifier for update.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        String validationError = validateProgramFields(title, dateStr, venue, objectives, budgetStr, capacityStr);
        if (validationError != null) {
            AuthFilter.setFlash(req, "warning", validationError);
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#edit-program-panel");
            return;
        }

        try {
            programDao.updateProgram(
                    programId,
                    title,
                    LocalDate.parse(dateStr),
                    time,
                    venue,
                    objectives,
                    Double.parseDouble(budgetStr),
                    Integer.parseInt(capacityStr),
                    registrationOpen,
                    resubmitToAdvisor,
                    currentUser
            );
            AuthFilter.setFlash(req, "success",
                    "Program '" + title + "' (" + programId + ") updated in permata_db"
                            + (resubmitToAdvisor ? " and resubmitted for Club Advisor approval." : "."));
        } catch (IllegalArgumentException ex) {
            AuthFilter.setFlash(req, "warning", ex.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#workspace-panel");
    }

    private void handleBranchPastEdition(HttpServletRequest req, HttpServletResponse resp, User currentUser)
            throws IOException, SQLException {

        String priorGroupId = safeId(req.getParameter("priorGroupId"));
        String newTitle = trimOrEmpty(req.getParameter("newEditionTitle"));
        String dateStr = trimOrEmpty(req.getParameter("branchDate"));
        String venue = trimOrEmpty(req.getParameter("branchVenue"));
        String budgetStr = trimOrEmpty(req.getParameter("branchBudgetRm"));
        String capacityStr = trimOrEmpty(req.getParameter("branchCapacity"));

        if (priorGroupId.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Please select a prior Program Group to branch from.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        LocalDate branchDate = null;
        if (!dateStr.isEmpty()) {
            try {
                branchDate = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                AuthFilter.setFlash(req, "warning", "Invalid event date format for branched edition (use YYYY-MM-DD).");
                resp.sendRedirect(req.getContextPath() + "/uc/programs");
                return;
            }
        }

        double budget = -1;
        if (!budgetStr.isEmpty()) {
            try {
                budget = Double.parseDouble(budgetStr);
                if (budget < 0) {
                    AuthFilter.setFlash(req, "warning", "Estimated budget must be 0.00 or greater.");
                    resp.sendRedirect(req.getContextPath() + "/uc/programs");
                    return;
                }
            } catch (NumberFormatException e) {
                AuthFilter.setFlash(req, "warning", "Invalid numeric value for branched budget.");
                resp.sendRedirect(req.getContextPath() + "/uc/programs");
                return;
            }
        }

        int capacity = -1;
        if (!capacityStr.isEmpty()) {
            try {
                capacity = Integer.parseInt(capacityStr);
                if (capacity < 1) {
                    AuthFilter.setFlash(req, "warning", "Participant capacity must be at least 1.");
                    resp.sendRedirect(req.getContextPath() + "/uc/programs");
                    return;
                }
            } catch (NumberFormatException e) {
                AuthFilter.setFlash(req, "warning", "Invalid integer value for branched capacity.");
                resp.sendRedirect(req.getContextPath() + "/uc/programs");
                return;
            }
        }

        ProgramGroup branched = programDao.branchFromPastGroup(
                priorGroupId, newTitle, branchDate, venue, budget, capacity, currentUser
        );
        if (branched != null) {
            AuthFilter.setFlash(req, "success",
                    "Created branched Program Group '" + branched.getGroupName() + "' (" + branched.getGroupId()
                            + ") linked to parent_group_id " + priorGroupId + " and submitted proposal for Club Advisor review.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(branched.getGroupId()));
        } else {
            AuthFilter.setFlash(req, "warning", "Selected parent Program Group was not found.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
        }
    }

    private void handleAssignWorkspaceRole(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {

        String groupId = safeId(req.getParameter("groupId"));
        String memberId = trimOrEmpty(req.getParameter("memberId"));
        String programRole = trimOrEmpty(req.getParameter("programRole"));
        String permissionScope = trimOrEmpty(req.getParameter("permissionScope"));

        if (groupId.isEmpty() || memberId.isEmpty() || programRole.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Validation failed: Member and Program Role Title are required.");
        } else {
            boolean saved = programGroupDao.addWorkspaceRole(
                    groupId,
                    memberId,
                    programRole,
                    permissionScope.isEmpty() ? "Scoped Workspace Task Execution" : permissionScope
            );
            if (saved) {
                AuthFilter.setFlash(req, "success",
                        "Assigned member " + memberId + " as '" + programRole + "' in workspace " + groupId + ".");
            }
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#workspace-panel");
    }

    private void handleAssignWorkspaceTask(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {

        String groupId = safeId(req.getParameter("groupId"));
        String taskTitle = trimOrEmpty(req.getParameter("taskTitle"));
        String assignedRole = trimOrEmpty(req.getParameter("assignedRole"));
        String dueDateStr = trimOrEmpty(req.getParameter("dueDate"));
        String status = trimOrEmpty(req.getParameter("status"));

        if (groupId.isEmpty() || taskTitle.isEmpty() || dueDateStr.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Validation failed: Task deliverable title and due date are required.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#workspace-panel");
            return;
        }

        try {
            LocalDate dueDate = LocalDate.parse(dueDateStr);
            programGroupDao.addWorkspaceTask(
                    groupId,
                    taskTitle,
                    assignedRole.isEmpty() ? "Committee Member" : assignedRole,
                    dueDate,
                    status.isEmpty() ? "Pending" : status
            );
            AuthFilter.setFlash(req, "success",
                    "Workspace task added to " + groupId + " and completion progress recalculated.");
        } catch (DateTimeParseException e) {
            AuthFilter.setFlash(req, "warning", "Invalid due date format (expected YYYY-MM-DD).");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#workspace-panel");
    }

    private void handleUpdateTaskStatus(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {

        String groupId = safeId(req.getParameter("groupId"));
        String taskId = safeId(req.getParameter("taskId"));
        String newStatus = trimOrEmpty(req.getParameter("status"));

        if (groupId.isEmpty() || taskId.isEmpty() || newStatus.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Missing task identifier or status.");
        } else if (programGroupDao.updateWorkspaceTaskStatus(groupId, taskId, newStatus)) {
            AuthFilter.setFlash(req, "success",
                    "Task " + taskId + " updated to '" + newStatus + "' and workspace progress recalculated.");
        } else {
            AuthFilter.setFlash(req, "warning", "Workspace task could not be found.");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#workspace-panel");
    }

    private void handlePostWorkspaceUpdate(HttpServletRequest req, HttpServletResponse resp, User currentUser)
            throws IOException, SQLException {

        String groupId = safeId(req.getParameter("groupId"));
        String message = trimOrEmpty(req.getParameter("updateMessage"));
        String attachmentName = trimOrEmpty(req.getParameter("attachmentName"));

        if (groupId.isEmpty() || message.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Please enter a workspace progress update note before posting.");
        } else if (programGroupDao.addWorkspaceUpdate(
                groupId, currentUser.getUserId(), currentUser.getFullName(), message, attachmentName)) {
            AuthFilter.setFlash(req, "success", "Workspace progress update saved to " + groupId + ".");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + groupId + "#workspace-panel");
    }

    /**
     * Validates all required program fields: title, date, venue, objectives, budget (>= 0), capacity (>= 1).
     */
    private String validateProgramFields(String title, String dateStr, String venue,
                                         String objectives, String budgetStr, String capacityStr) {
        if (title.isEmpty()) {
            return "Validation error: Program title is required.";
        }
        if (title.length() > 160) {
            return "Validation error: Program title must not exceed 160 characters.";
        }
        if (dateStr.isEmpty()) {
            return "Validation error: Event date is required.";
        }
        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            return "Validation error: Event date must be a valid YYYY-MM-DD date.";
        }
        if (venue.isEmpty()) {
            return "Validation error: Program venue is required.";
        }
        if (venue.length() > 160) {
            return "Validation error: Program venue must not exceed 160 characters.";
        }
        if (objectives.isEmpty()) {
            return "Validation error: Program objectives are required.";
        }
        if (budgetStr.isEmpty()) {
            return "Validation error: Estimated budget (RM) is required.";
        }
        try {
            double budget = Double.parseDouble(budgetStr);
            if (Double.isNaN(budget) || Double.isInfinite(budget) || budget < 0) {
                return "Validation error: Estimated budget must be 0.00 or greater.";
            }
        } catch (NumberFormatException e) {
            return "Validation error: Estimated budget must be a valid number.";
        }
        if (capacityStr.isEmpty()) {
            return "Validation error: Participant capacity is required.";
        }
        try {
            int capacity = Integer.parseInt(capacityStr);
            if (capacity < 1) {
                return "Validation error: Participant capacity must be at least 1.";
            }
        } catch (NumberFormatException e) {
            return "Validation error: Participant capacity must be a valid whole number.";
        }
        return null;
    }

    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }

    private static String safeId(String id) {
        return (id == null) ? "" : id.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
