package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.Program;
import com.permata.model.ProgramGroup;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * UC-02 Controller: Manage & Monitor Programs (/uc/programs).
 * Implements Create Program proposal flow, Club Advisor review flow,
 * "Create Branch from Past Edition", and Program Group workspace actions
 * (program-level RBAC scope, task progress, and updates).
 */
public class ProgramServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        DemoStore store = DemoStore.getInstance();
        List<Program> programs = store.getAllPrograms();
        List<ProgramGroup> groups = store.getAllProgramGroups();
        List<ProgramGroup> pastGroups = store.getPastProgramGroups();

        String groupId = req.getParameter("groupId");
        ProgramGroup selectedGroup = (groupId != null && !groupId.trim().isEmpty())
                ? store.getProgramGroupById(groupId.trim())
                : null;
        if (selectedGroup == null) {
            selectedGroup = store.getProgramGroupById("PG-2026-01");
            if (selectedGroup == null && !groups.isEmpty()) {
                selectedGroup = groups.get(0);
            }
        }

        Program linkedProgram = (selectedGroup != null)
                ? store.getProgramById(selectedGroup.getProgramId())
                : null;

        req.setAttribute("activeNav", "programs");
        req.setAttribute("pageTitle", "UC-02: Manage & Monitor Programs");
        req.setAttribute("programs", programs);
        req.setAttribute("programGroups", groups);
        req.setAttribute("pastProgramGroups", pastGroups);
        req.setAttribute("selectedGroup", selectedGroup);
        req.setAttribute("selectedProgram", linkedProgram);
        req.setAttribute("users", store.getAllUsers());

        req.getRequestDispatcher("/WEB-INF/views/programs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");
        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        String action = req.getParameter("action");

        if (action == null) {
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        switch (action) {
            case "createProgram":
                handleCreateProgram(req, resp, store, currentUser);
                break;
            case "branchPastEdition":
                handleBranchPastEdition(req, resp, store, currentUser);
                break;
            case "advisorReview":
                handleAdvisorReview(req, resp, store, currentUser);
                break;
            case "assignWorkspaceRole":
                handleAssignWorkspaceRole(req, resp, store, currentUser);
                break;
            case "assignWorkspaceTask":
                handleAssignWorkspaceTask(req, resp, store, currentUser);
                break;
            case "postWorkspaceUpdate":
                handlePostWorkspaceUpdate(req, resp, store, currentUser);
                break;
            default:
                resp.sendRedirect(req.getContextPath() + "/uc/programs");
                break;
        }
    }

    private void handleCreateProgram(HttpServletRequest req, HttpServletResponse resp,
                                     DemoStore store, User currentUser) throws IOException {
        if (!currentUser.isExcoOrAdmin()) {
            AuthFilter.setFlash(req, "warning",
                    "RBAC Check (Controller): Creating programs requires Executive Committee (Exco) or High Committee (Admin) role.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        String title = trimOrEmpty(req.getParameter("title"));
        String date = trimOrEmpty(req.getParameter("date"));
        String time = trimOrEmpty(req.getParameter("time"));
        String venue = trimOrEmpty(req.getParameter("venue"));
        String objectives = trimOrEmpty(req.getParameter("objectives"));
        String budgetStr = trimOrEmpty(req.getParameter("budgetRm"));
        String capacityStr = trimOrEmpty(req.getParameter("capacity"));
        boolean repeating = "yes".equalsIgnoreCase(req.getParameter("repeatingAnnual"));
        String priorGroupId = trimOrEmpty(req.getParameter("priorProgramGroupId"));

        double budget = parseDoubleOrDefault(budgetStr, -1);
        int capacity = parseIntOrDefault(capacityStr, 80);

        if (title.isEmpty() || date.isEmpty() || venue.isEmpty() || objectives.isEmpty() || budget < 0) {
            AuthFilter.setFlash(req, "warning",
                    "Validation Check (Activity Diagram): Details incomplete — please enter program title, date, venue, objectives, and valid budget.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        Program created = store.createProgramProposal(
                title, date, time, venue, objectives, budget, capacity, repeating, priorGroupId, currentUser
        );
        AuthFilter.setFlash(req, "info",
                "Prototype dummy action: Program '" + created.getTitle()
                        + "' submitted — Pending Advisor approval (Workspace " + created.getProgramGroupId() + " initialized).");
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + created.getProgramGroupId());
    }

    private void handleBranchPastEdition(HttpServletRequest req, HttpServletResponse resp,
                                         DemoStore store, User currentUser) throws IOException {
        if (!currentUser.isExcoOrAdmin()) {
            AuthFilter.setFlash(req, "warning",
                    "RBAC Check (Controller): Annual workspace branching requires Executive Committee (Exco) or High Committee (Admin) role.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        String priorGroupId = trimOrEmpty(req.getParameter("priorGroupId"));
        String newTitle = trimOrEmpty(req.getParameter("newEditionTitle"));

        ProgramGroup branched = store.branchFromPastEdition(priorGroupId, newTitle, currentUser);
        if (branched != null) {
            AuthFilter.setFlash(req, "success",
                    "Change successful (mock): Created 2026 branch workspace '" + branched.getGroupName()
                            + "' (" + branched.getGroupId() + ") linked to prior edition " + priorGroupId + ".");
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + branched.getGroupId());
        } else {
            AuthFilter.setFlash(req, "warning", "Please select a valid prior-year Program Group to branch.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
        }
    }

    private void handleAdvisorReview(HttpServletRequest req, HttpServletResponse resp,
                                     DemoStore store, User currentUser) throws IOException {
        if (!currentUser.isAdvisor() && !currentUser.isAdmin()) {
            AuthFilter.setFlash(req, "warning",
                    "RBAC Check (Controller): Reviewing program proposals requires UMT Club Advisor privileges. Use 'Switch Demo Role' above to test as Club Advisor.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs");
            return;
        }

        String programId = trimOrEmpty(req.getParameter("programId"));
        String decision = trimOrEmpty(req.getParameter("decision"));
        String feedback = trimOrEmpty(req.getParameter("advisorFeedback"));
        boolean approve = "approve".equalsIgnoreCase(decision);

        boolean ok = store.reviewProgramProposal(programId, approve, feedback);
        Program p = store.getProgramById(programId);
        String groupRedirect = (p != null) ? "?groupId=" + p.getProgramGroupId() : "";

        if (ok) {
            AuthFilter.setFlash(req, approve ? "success" : "warning",
                    "Change successful (mock): Club Advisor review recorded — Program " + programId
                            + " status updated to '" + (approve ? "Approved" : "Rejected") + "'.");
        } else {
            AuthFilter.setFlash(req, "warning", "Program proposal not found.");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs" + groupRedirect);
    }

    private void handleAssignWorkspaceRole(HttpServletRequest req, HttpServletResponse resp,
                                           DemoStore store, User currentUser) throws IOException {
        String groupId = trimOrEmpty(req.getParameter("groupId"));
        if (!currentUser.isExcoOrAdmin()) {
            AuthFilter.setFlash(req, "warning",
                    "RBAC Scope Check: Only Exco / Program Directors or High Committee can assign program-level roles.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(groupId));
            return;
        }

        String memberId = trimOrEmpty(req.getParameter("memberId"));
        String programRole = trimOrEmpty(req.getParameter("programRole"));
        String permissionScope = trimOrEmpty(req.getParameter("permissionScope"));

        if (programRole.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Please specify a valid program role title.");
        } else if (store.addWorkspaceRole(groupId, memberId, programRole,
                permissionScope.isEmpty() ? "Scoped Workspace Task Execution" : permissionScope)) {
            AuthFilter.setFlash(req, "success",
                    "Change successful (mock): Member " + memberId + " assigned to program role '"
                            + programRole + "' within " + groupId + ".");
        } else {
            AuthFilter.setFlash(req, "warning", "Unable to assign member to workspace.");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(groupId));
    }

    private void handleAssignWorkspaceTask(HttpServletRequest req, HttpServletResponse resp,
                                           DemoStore store, User currentUser) throws IOException {
        String groupId = trimOrEmpty(req.getParameter("groupId"));
        if (!currentUser.isExcoOrAdmin()) {
            AuthFilter.setFlash(req, "warning",
                    "RBAC Scope Check: Only Exco / Program Directors or High Committee can assign workspace tasks.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(groupId));
            return;
        }

        String taskTitle = trimOrEmpty(req.getParameter("taskTitle"));
        String assignedRole = trimOrEmpty(req.getParameter("assignedRole"));
        String dueDate = trimOrEmpty(req.getParameter("dueDate"));

        if (taskTitle.isEmpty() || dueDate.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Validation Check: Please provide both task description and due date.");
        } else if (store.addWorkspaceTask(groupId, taskTitle,
                assignedRole.isEmpty() ? "Committee Member" : assignedRole, dueDate)) {
            AuthFilter.setFlash(req, "success",
                    "Change successful (mock): Task added to " + groupId + " and workspace progress updated.");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(groupId));
    }

    private void handlePostWorkspaceUpdate(HttpServletRequest req, HttpServletResponse resp,
                                           DemoStore store, User currentUser) throws IOException {
        String groupId = trimOrEmpty(req.getParameter("groupId"));
        if (!currentUser.isCanManagePrograms()) {
            AuthFilter.setFlash(req, "warning",
                    "RBAC Scope Check: Posting workspace updates requires committee or advisor scope.");
            resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(groupId));
            return;
        }

        String message = trimOrEmpty(req.getParameter("updateMessage"));
        String attachmentName = trimOrEmpty(req.getParameter("attachmentName"));

        if (message.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Please enter an update note before posting.");
        } else if (store.addWorkspaceUpdate(groupId, currentUser.getFullName(), message, attachmentName)) {
            AuthFilter.setFlash(req, "info",
                    "Prototype dummy action: Workspace update & file placeholder saved to " + groupId + " (mock).");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/programs?groupId=" + safeId(groupId));
    }

    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }

    private static String safeId(String id) {
        return (id == null) ? "" : id.replaceAll("[^a-zA-Z0-9_-]", "");
    }

    private static double parseDoubleOrDefault(String s, double fallback) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int parseIntOrDefault(String s, int fallback) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
