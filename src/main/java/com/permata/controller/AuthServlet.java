package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication Controller handling /login, /logout, and /switch-role.
 * Login-only institutional design (no self-signup route or form).
 */
public class AuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            handleLogout(req, resp);
            return;
        }
        if ("/switch-role".equals(path)) {
            handleSwitchRole(req, resp);
            return;
        }

        // /login GET
        HttpSession existing = req.getSession(false);
        if (existing != null && existing.getAttribute(AuthFilter.SESSION_USER_KEY) != null
                && !"1".equals(req.getParameter("force"))) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        req.setAttribute("presetUsers", DemoStore.getInstance().getPresetDemoUsers());
        req.setAttribute("pageTitle", "Sign In — PERMATA Club Management System");
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if ("/logout".equals(path)) {
            handleLogout(req, resp);
            return;
        }
        if ("/switch-role".equals(path)) {
            handleSwitchRole(req, resp);
            return;
        }

        // /login POST
        DemoStore store = DemoStore.getInstance();
        String presetRole = req.getParameter("presetRole");
        String identifier = req.getParameter("identifier");
        String password = req.getParameter("password");

        User authenticatedUser = null;

        // 1. Check if a preset demo account was chosen directly or via selector
        if (presetRole != null && !presetRole.trim().isEmpty() && !"CUSTOM".equalsIgnoreCase(presetRole.trim())) {
            authenticatedUser = store.findPresetUserByRole(presetRole.trim());
        } else if (identifier != null && !identifier.trim().isEmpty()) {
            User candidate = store.findUserByIdOrEmail(identifier.trim());
            if (candidate != null) {
                // In 30% prototype mode, accept matching demo password or any non-empty password for demo roster IDs
                if (password != null && !password.trim().isEmpty()) {
                    authenticatedUser = candidate;
                }
            }
        }

        if (authenticatedUser == null) {
            req.setAttribute("loginError",
                    "Invalid Matric/Staff ID or empty password. Select a Preset Demo Account or use a roster ID (e.g., S68412) with password 'permata123'.");
            req.setAttribute("enteredIdentifier", identifier);
            req.setAttribute("presetUsers", store.getPresetDemoUsers());
            req.setAttribute("pageTitle", "Sign In — PERMATA Club Management System");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        session.setAttribute(AuthFilter.SESSION_USER_KEY, authenticatedUser);
        AuthFilter.setFlash(req, "success",
                "Signed in to 30% Prototype as " + authenticatedUser.getFullName()
                        + " [" + authenticatedUser.getRoleLabel() + "].");
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?loggedOut=1");
    }

    private void handleSwitchRole(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String roleCode = req.getParameter("role");
        String returnTo = sanitizeReturnPath(req.getParameter("returnTo"));

        DemoStore store = DemoStore.getInstance();
        User switched = store.findPresetUserByRole(roleCode != null ? roleCode : "ADMIN");

        HttpSession session = req.getSession(true);
        session.setAttribute(AuthFilter.SESSION_USER_KEY, switched);
        AuthFilter.setFlash(req, "info",
                "30% Demo Role Switch: Active session switched to " + switched.getRoleLabel()
                        + " — " + switched.getFullName() + " (" + switched.getUserId() + ").");
        resp.sendRedirect(req.getContextPath() + returnTo);
    }

    private String sanitizeReturnPath(String returnTo) {
        if (returnTo == null || returnTo.trim().isEmpty()) {
            return "/dashboard";
        }
        String trimmed = returnTo.trim();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.contains("://")) {
            return "/dashboard";
        }
        return trimmed;
    }
}
