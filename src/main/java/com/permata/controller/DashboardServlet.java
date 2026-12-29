package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.Program;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Main Dashboard Controller (/dashboard).
 * Aggregates summary card metrics from DemoStore and forwards to /WEB-INF/views/dashboard.jsp.
 */
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);

        List<Program> programs2026 = store.getActive2026Programs();
        int pendingApprovals = 0;
        for (Program p : programs2026) {
            if ("Pending Advisor Approval".equalsIgnoreCase(p.getApprovalStatus())) {
                pendingApprovals++;
            }
        }

        req.setAttribute("activeNav", "dashboard");
        req.setAttribute("pageTitle", "Dashboard — PERMATA Club Management System");

        // Summary Card Metrics
        req.setAttribute("activeProgramCount", programs2026.size());
        req.setAttribute("programGroupCount", store.getAllProgramGroups().size());
        req.setAttribute("archivedDocCount", store.getAllDocuments().size());
        req.setAttribute("sponsorCount", store.getAllSponsors().size());
        req.setAttribute("pendingApprovalCount", pendingApprovals);
        req.setAttribute("myRegistrationCount", store.getRegistrationsForUser(currentUser.getUserId()).size());

        // Quick preview tables on dashboard
        req.setAttribute("recentPrograms", programs2026);
        req.setAttribute("recentDocuments", store.getAllDocuments());

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String action = req.getParameter("action");
        if ("resetDemo".equalsIgnoreCase(action)) {
            DemoStore store = DemoStore.getInstance();
            HttpSession session = req.getSession();
            User current = (User) session.getAttribute(AuthFilter.SESSION_USER_KEY);
            String currentRole = (current != null) ? current.getRoleCode() : "ADMIN";

            store.resetToDefaults();
            session.setAttribute(AuthFilter.SESSION_USER_KEY, store.findPresetUserByRole(currentRole));
            AuthFilter.setFlash(req, "info",
                    "Prototype dummy action: All in-memory mock records have been reset to default UMT PERMATA demo state.");
        }
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
