package com.permata.controller;

import com.permata.dao.ProgramDao;
import com.permata.dao.ProgramGroupDao;
import com.permata.dao.RegistrationDao;
import com.permata.model.DemoStore;
import com.permata.model.Program;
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
 * Main Dashboard Controller (/dashboard).
 * Queries live program, workspace, proposal approval, and registration metrics from permata_db,
 * while keeping lightweight archive/CRM summary counts for UC-04 and UC-05 stubs.
 */
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ProgramDao programDao = new ProgramDao();
    private final ProgramGroupDao programGroupDao = new ProgramGroupDao();
    private final RegistrationDao registrationDao = new RegistrationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);
        DemoStore stubStore = DemoStore.getInstance();

        req.setAttribute("activeNav", "dashboard");
        req.setAttribute("pageTitle", "Dashboard — PERMATA Club Management System");

        try {
            List<Program> currentPrograms = programDao.findCurrentPrograms();
            int pendingApprovals = 0;
            for (Program p : currentPrograms) {
                if ("Pending Advisor Approval".equalsIgnoreCase(p.getApprovalStatus())) {
                    pendingApprovals++;
                }
            }

            req.setAttribute("activeProgramCount", currentPrograms.size());
            req.setAttribute("programGroupCount", programGroupDao.countProgramGroups());
            req.setAttribute("pendingApprovalCount", pendingApprovals);
            req.setAttribute("myRegistrationCount", registrationDao.countRegistrationsForUser(currentUser.getUserId()));
            req.setAttribute("recentPrograms", currentPrograms);
        } catch (SQLException e) {
            getServletContext().log("Database error loading dashboard metrics", e);
            req.setAttribute("flashType", "error");
            req.setAttribute("flashMessage",
                    "Database query error: Please verify XAMPP MySQL is running and permata_db is initialized (" + e.getMessage() + ").");
            req.setAttribute("activeProgramCount", 0);
            req.setAttribute("programGroupCount", 0);
            req.setAttribute("pendingApprovalCount", 0);
            req.setAttribute("myRegistrationCount", 0);
            req.setAttribute("recentPrograms", Collections.emptyList());
        }

        // Lightweight stub counts for optional UC-04 & UC-05 sidebar modules
        req.setAttribute("archivedDocCount", stubStore.getAllDocuments().size());
        req.setAttribute("sponsorCount", stubStore.getAllSponsors().size());
        req.setAttribute("recentDocuments", stubStore.getAllDocuments());

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
