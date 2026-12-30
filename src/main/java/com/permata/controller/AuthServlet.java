package com.permata.controller;

import com.permata.dao.UserDao;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Authentication Controller handling /login, /logout, and /switch-role.
 * Login-only design (no self-signup route or form), backed by permata_db.users.
 */
public class AuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserDao userDao = new UserDao();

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

        loadPresetsForLogin(req);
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

        // /login POST — strictly verified against permata_db.users
        String identifier = req.getParameter("identifier");
        String password = req.getParameter("password");

        try {
            User authenticatedUser = userDao.authenticate(identifier, password);
            if (authenticatedUser == null) {
                req.setAttribute("loginError",
                        "Invalid Matric/Staff ID, email, or password. Please check your credentials in permata_db.");
                req.setAttribute("enteredIdentifier", identifier);
                loadPresetsForLogin(req);
                req.setAttribute("pageTitle", "Sign In — PERMATA Club Management System");
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(AuthFilter.SESSION_USER_KEY, authenticatedUser);
            AuthFilter.setFlash(req, "success",
                    "Signed in as " + authenticatedUser.getFullName()
                            + " [" + authenticatedUser.getRoleLabel() + "].");
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            getServletContext().log("Database error during login authentication", e);
            req.setAttribute("loginError",
                    "Database connection failed: Ensure XAMPP MySQL is running on port 3306 and permata_db is initialized ("
                            + e.getMessage() + ").");
            req.setAttribute("enteredIdentifier", identifier);
            req.setAttribute("presetUsers", Collections.emptyList());
            req.setAttribute("pageTitle", "Sign In — PERMATA Club Management System");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    private void loadPresetsForLogin(HttpServletRequest req) {
        try {
            List<User> presets = userDao.findPresetDemoUsers();
            req.setAttribute("presetUsers", presets);
        } catch (SQLException e) {
            getServletContext().log("Unable to query preset users from permata_db", e);
            req.setAttribute("presetUsers", Collections.emptyList());
            req.setAttribute("dbWarning",
                    "Unable to reach permata_db on localhost:3306. Start MySQL in XAMPP and import sql/schema.sql and sql/seed.sql.");
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?loggedOut=1");
    }

    private void handleSwitchRole(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute(AuthFilter.SESSION_USER_KEY) : null;
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?authRequired=1");
            return;
        }

        String roleCode = req.getParameter("role");
        String returnTo = sanitizeReturnPath(req.getParameter("returnTo"));

        try {
            User switched = userDao.findPresetUserByRole(roleCode != null ? roleCode : "HIGH_COMMITTEE");
            if (switched != null) {
                session.setAttribute(AuthFilter.SESSION_USER_KEY, switched);
                AuthFilter.setFlash(req, "info",
                        "Session role switched to " + switched.getRoleLabel()
                                + " — " + switched.getFullName() + " (" + switched.getUserId() + ").");
            } else {
                AuthFilter.setFlash(req, "warning", "Requested role account was not found in permata_db.");
            }
        } catch (SQLException e) {
            getServletContext().log("Database error during role switch", e);
            AuthFilter.setFlash(req, "error", "Database error while switching role: " + e.getMessage());
        }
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
