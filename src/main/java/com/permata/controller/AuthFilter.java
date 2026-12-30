package com.permata.controller;

import com.permata.model.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Server-side Authentication & Role-Based Access Control (RBAC) Guard Filter.
 * - Redirects unauthenticated visitors on /dashboard, /uc/*, and /switch-role to /login.
 * - Enforces route-level role authorization (HTTP 403 + /WEB-INF/views/access-denied.jsp).
 * - Unpacks Post-Redirect-Get (PRG) flash banners for pure JSTL/EL views.
 */
public class AuthFilter implements Filter {

    public static final String SESSION_USER_KEY = "currentUser";
    public static final String FLASH_MSG_KEY = "flashMessage";
    public static final String FLASH_TYPE_KEY = "flashType";

    @Override
    public void init(FilterConfig filterConfig) {
        // No filter initialization required
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute(SESSION_USER_KEY) : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?authRequired=1");
            return;
        }

        // Prevent browser caching of protected views after logout
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        // Provide current request path + query for topbar role switcher
        String servletPath = req.getServletPath();
        String query = req.getQueryString();
        req.setAttribute("currentReturnPath", (query != null && !query.isEmpty())
                ? servletPath + "?" + query
                : servletPath);

        // Unpack PRG flash status banner on GET requests
        if ("GET".equalsIgnoreCase(req.getMethod()) && session != null) {
            Object flashMsg = session.getAttribute(FLASH_MSG_KEY);
            Object flashType = session.getAttribute(FLASH_TYPE_KEY);
            if (flashMsg != null) {
                req.setAttribute(FLASH_MSG_KEY, flashMsg);
                req.setAttribute(FLASH_TYPE_KEY, flashType != null ? flashType : "info");
                session.removeAttribute(FLASH_MSG_KEY);
                session.removeAttribute(FLASH_TYPE_KEY);
            }
        }

        // Server-side route-level role enforcement for split UC-02 perspectives
        if ("/uc/programs".equals(servletPath) && !currentUser.isCanManagePrograms()) {
            renderAccessDenied(
                    req,
                    resp,
                    "High Committee (HIGH_COMMITTEE) or Executive Committee (COMMITTEE / EXCO)",
                    "Program creation, editing, workspace management, task updates, and annual edition branching are restricted strictly to Committee officers."
            );
            return;
        }

        if ("/uc/advisor-reviews".equals(servletPath) && !currentUser.isClubAdvisor()) {
            renderAccessDenied(
                    req,
                    resp,
                    "Club Advisor (CLUB_ADVISOR)",
                    "The Advisor Proposal Review module is restricted strictly to the Club Advisor role."
            );
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // No teardown required
    }

    public static void setFlash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute(FLASH_TYPE_KEY, type);
        session.setAttribute(FLASH_MSG_KEY, message);
    }

    public static void renderAccessDenied(HttpServletRequest req, HttpServletResponse resp,
                                          String requiredRoles, String deniedReason)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("pageTitle", "403 Access Denied — PERMATA Club Management System");
        req.setAttribute("requiredRoles", requiredRoles);
        req.setAttribute("deniedReason", deniedReason);
        req.getRequestDispatcher("/WEB-INF/views/access-denied.jsp").forward(req, resp);
    }
}
