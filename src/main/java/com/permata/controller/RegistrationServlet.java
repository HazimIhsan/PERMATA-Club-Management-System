package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.Program;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * UC-03 Controller: View & Register for Program (/uc/register).
 * Follows the UC-03 Activity Diagram: list available programs, inspect details
 * (date, time, venue, capacity/slots), check existing registration, check available slots,
 * reserve slot or cancel registration to release slot.
 */
public class RegistrationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);

        List<Program> programs = store.getRegistrablePrograms();
        String selectedId = req.getParameter("programId");
        Program selectedProgram = (selectedId != null && !selectedId.trim().isEmpty())
                ? store.getProgramById(selectedId.trim())
                : null;
        if (selectedProgram == null && !programs.isEmpty()) {
            selectedProgram = programs.get(0);
        }

        Map<String, Boolean> registeredMap = store.getRegisteredProgramMapForUser(currentUser.getUserId());
        boolean selectedIsRegistered = selectedProgram != null
                && Boolean.TRUE.equals(registeredMap.get(selectedProgram.getProgramId()));

        req.setAttribute("activeNav", "register");
        req.setAttribute("pageTitle", "UC-03: View & Register for Program");
        req.setAttribute("programs", programs);
        req.setAttribute("selectedProgram", selectedProgram);
        req.setAttribute("selectedIsRegistered", selectedIsRegistered);
        req.setAttribute("registeredMap", registeredMap);
        req.setAttribute("myRegistrations", store.getRegistrationsForUser(currentUser.getUserId()));

        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");
        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);

        String action = req.getParameter("action");
        String programId = req.getParameter("programId");
        String cleanId = (programId == null) ? "" : programId.replaceAll("[^a-zA-Z0-9_-]", "");
        Program program = store.getProgramById(cleanId);
        String programTitle = (program != null) ? program.getTitle() : cleanId;

        if ("cancel".equalsIgnoreCase(action)) {
            boolean cancelled = store.cancelRegistration(currentUser.getUserId(), cleanId);
            if (cancelled) {
                AuthFilter.setFlash(req, "info",
                        "Prototype dummy action: Registration cancelled for '" + programTitle
                                + "' — 1 slot released back to available capacity (mock).");
            } else {
                AuthFilter.setFlash(req, "warning", "No active registration found to cancel.");
            }
            resp.sendRedirect(req.getContextPath() + "/uc/register?programId=" + cleanId);
            return;
        }

        // Default POST action: register
        String result = store.registerUserForProgram(currentUser, cleanId);
        switch (result) {
            case "CONFIRMED":
                AuthFilter.setFlash(req, "success",
                        "Slot reserved (mock): Registration confirmed for '" + programTitle
                                + "'! Simulated confirmation email sent to " + currentUser.getEmail() + ".");
                break;
            case "ALREADY_REGISTERED":
                AuthFilter.setFlash(req, "info",
                        "Already registered (Activity Diagram check): You already hold a confirmed seat for '"
                                + programTitle + "'. Use 'Cancel Registration' to release your slot.");
                break;
            case "NO_SLOTS":
                AuthFilter.setFlash(req, "warning",
                        "No slots available (Activity Diagram check): '" + programTitle
                                + "' has reached full capacity (0 slots left).");
                break;
            default:
                AuthFilter.setFlash(req, "warning", "Selected program is unavailable for registration.");
                break;
        }
        resp.sendRedirect(req.getContextPath() + "/uc/register?programId=" + cleanId);
    }
}
