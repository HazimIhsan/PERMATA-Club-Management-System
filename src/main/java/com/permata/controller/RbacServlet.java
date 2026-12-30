package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.RoleScope;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * UC-01 Controller: Manage User Roles (RBAC) (/uc/rbac).
 * Displays committee directory, role/scope assignment form, and Advisor approval badges.
 */
public class RbacServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        DemoStore store = DemoStore.getInstance();
        List<User> allUsers = store.getAllUsers();
        List<RoleScope> roleScopes = store.getAllRoleScopes();

        String editUserId = req.getParameter("editUser");
        User selectedUser = null;
        if (editUserId != null && !editUserId.trim().isEmpty()) {
            selectedUser = store.findUserByIdOrEmail(editUserId.trim());
        }
        if (selectedUser == null && !allUsers.isEmpty()) {
            // Default selection to an Exco with Pending Advisor Approval for instant demoing
            selectedUser = store.findUserByIdOrEmail("S69112");
            if (selectedUser == null) {
                selectedUser = allUsers.get(0);
            }
        }

        RoleScope selectedScope = (selectedUser != null)
                ? store.getRoleScopeForUser(selectedUser.getUserId())
                : null;

        req.setAttribute("activeNav", "rbac");
        req.setAttribute("pageTitle", "UC-01: Manage User Roles (RBAC)");
        req.setAttribute("users", allUsers);
        req.setAttribute("roleScopes", roleScopes);
        req.setAttribute("selectedUser", selectedUser);
        req.setAttribute("selectedScope", selectedScope);
        req.setAttribute("programGroups", store.getAllProgramGroups());

        req.getRequestDispatcher("/WEB-INF/views/rbac.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        String action = req.getParameter("action");
        String targetUserId = req.getParameter("userId");

        if ("advisorEndorse".equalsIgnoreCase(action)) {
            if (!currentUser.isAdvisor() && !currentUser.isAdmin()) {
                AuthFilter.renderAccessDenied(
                        req,
                        resp,
                        "Club Advisor (CLUB_ADVISOR) or High Committee (HIGH_COMMITTEE)",
                        "RBAC endorsement requires Club Advisor or High Committee privileges."
                );
                return;
            }
            String decision = req.getParameter("decision");
            String status = "Revision Requested".equalsIgnoreCase(decision)
                    ? "Revision Requested"
                    : "Approved";
            boolean ok = store.updateRbacAdvisorDecision(targetUserId, status);
            if (ok) {
                AuthFilter.setFlash(req, "success",
                        "Change successful (mock): Advisor endorsement status for " + targetUserId
                                + " updated to '" + status + "'.");
            } else {
                AuthFilter.setFlash(req, "warning", "Unable to locate member record for endorsement.");
            }
            resp.sendRedirect(req.getContextPath() + "/uc/rbac?editUser=" + encodeParam(targetUserId));
            return;
        }

        // Default POST action: updateRole (High Committee only)
        if (!currentUser.isAdmin()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "High Committee (HIGH_COMMITTEE)",
                    "Modifying club-level roles and permission scopes is restricted to High Committee."
            );
            return;
        }

        String newRoleCode = req.getParameter("roleCode");
        String positionTitle = req.getParameter("positionTitle");
        String scopeType = req.getParameter("scopeType");
        String scopeTarget = req.getParameter("scopeTarget");
        String academicSession = req.getParameter("academicSession");

        boolean updated = store.updateUserRoleAndScope(
                targetUserId, newRoleCode, positionTitle, scopeType, scopeTarget, academicSession
        );

        if (updated) {
            if (currentUser.getUserId().equalsIgnoreCase(targetUserId)) {
                req.getSession().setAttribute(AuthFilter.SESSION_USER_KEY, store.findUserByIdOrEmail(targetUserId));
            }
            AuthFilter.setFlash(req, "info",
                    "Prototype dummy action: Role & scope updated for " + targetUserId
                            + " — Pending Advisor approval (mock).");
        } else {
            AuthFilter.setFlash(req, "warning", "Member record not found in mock store.");
        }
        resp.sendRedirect(req.getContextPath() + "/uc/rbac?editUser=" + encodeParam(targetUserId));
    }

    private String encodeParam(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
