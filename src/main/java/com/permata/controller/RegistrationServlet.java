package com.permata.controller;

import com.permata.dao.ProgramDao;
import com.permata.dao.RegistrationDao;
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
import java.util.Map;

/**
 * UC-03 Controller: View & Register for Program (/uc/register).
 * Queries live Approved & Open programs and remaining slot counts from permata_db,
 * and delegates registration & cancellation to transactional RegistrationDao methods (PRG).
 */
public class RegistrationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ProgramDao programDao = new ProgramDao();
    private final RegistrationDao registrationDao = new RegistrationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);

        req.setAttribute("activeNav", "register");
        req.setAttribute("pageTitle", "UC-03: View & Register for Program — PERMATA Club Management System");

        try {
            List<Program> programs = programDao.findRegistrablePrograms();
            String selectedId = req.getParameter("programId");
            Program selectedProgram = null;
            if (selectedId != null && !selectedId.trim().isEmpty()) {
                for (Program p : programs) {
                    if (p.getProgramId().equalsIgnoreCase(selectedId.trim())) {
                        selectedProgram = p;
                        break;
                    }
                }
            }
            if (selectedProgram == null && !programs.isEmpty()) {
                selectedProgram = programs.get(0);
            }

            Map<String, Boolean> registeredMap = registrationDao.findRegisteredProgramMapForUser(currentUser.getUserId());
            boolean selectedIsRegistered = selectedProgram != null
                    && Boolean.TRUE.equals(registeredMap.get(selectedProgram.getProgramId()));

            req.setAttribute("programs", programs);
            req.setAttribute("selectedProgram", selectedProgram);
            req.setAttribute("selectedIsRegistered", selectedIsRegistered);
            req.setAttribute("registeredMap", registeredMap);
            req.setAttribute("myRegistrations", registrationDao.findRegistrationsForUser(currentUser.getUserId()));
        } catch (SQLException e) {
            getServletContext().log("Database error in RegistrationServlet.doGet", e);
            req.setAttribute("flashType", "error");
            req.setAttribute("flashMessage", "Database error querying open programs: " + e.getMessage());
            req.setAttribute("programs", Collections.emptyList());
            req.setAttribute("registeredMap", Collections.emptyMap());
            req.setAttribute("myRegistrations", Collections.emptyList());
        }

        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);

        String action = req.getParameter("action");
        String programId = req.getParameter("programId");
        String cleanId = (programId == null) ? "" : programId.replaceAll("[^a-zA-Z0-9_-]", "");

        if (cleanId.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Please select a valid program.");
            resp.sendRedirect(req.getContextPath() + "/uc/register");
            return;
        }

        try {
            Program program = programDao.findProgramById(cleanId);
            String programTitle = (program != null) ? program.getTitle() : cleanId;

            if ("cancel".equalsIgnoreCase(action)) {
                boolean cancelled = registrationDao.cancelRegistration(currentUser.getUserId(), cleanId);
                if (cancelled) {
                    AuthFilter.setFlash(req, "info",
                            "Registration cancelled for '" + programTitle
                                    + "'. One participant slot has been released back to available capacity.");
                } else {
                    AuthFilter.setFlash(req, "warning", "No active registration found to cancel.");
                }
                resp.sendRedirect(req.getContextPath() + "/uc/register?programId=" + cleanId);
                return;
            }

            // Default POST action: register
            String result = registrationDao.registerUserForProgram(currentUser, cleanId);
            switch (result) {
                case "CONFIRMED":
                    AuthFilter.setFlash(req, "success",
                            "Registration confirmed for '" + programTitle
                                    + "'! Your seat has been reserved in permata_db for " + currentUser.getFullName() + ".");
                    break;
                case "ALREADY_REGISTERED":
                    AuthFilter.setFlash(req, "info",
                            "Duplicate registration prevented: You already hold a confirmed seat for '"
                                    + programTitle + "'.");
                    break;
                case "NO_SLOTS":
                    AuthFilter.setFlash(req, "warning",
                            "Registration unsuccessful: '" + programTitle
                                    + "' has reached full capacity (0 slots remaining).");
                    break;
                case "NOT_OPEN":
                default:
                    AuthFilter.setFlash(req, "warning",
                            "Selected program is not currently approved and open for registration.");
                    break;
            }
        } catch (SQLException e) {
            getServletContext().log("Database transaction error in RegistrationServlet.doPost", e);
            AuthFilter.setFlash(req, "error", "Registration transaction rolled back due to database error: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/uc/register?programId=" + cleanId);
    }
}
