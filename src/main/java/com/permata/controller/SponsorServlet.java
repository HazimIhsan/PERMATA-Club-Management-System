package com.permata.controller;

import com.permata.model.DemoStore;
import com.permata.model.Sponsor;
import com.permata.model.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * UC-05 Controller: Manage Sponsorship Directory (CRM) (/uc/sponsors).
 * Supports search/filter/sort over sponsor directory and Add/Update Sponsor dummy CRM form.
 */
public class SponsorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        DemoStore store = DemoStore.getInstance();

        String keyword = req.getParameter("q");
        String statusFilter = req.getParameter("status");
        String sortBy = req.getParameter("sort");
        String editId = req.getParameter("editId");

        List<Sponsor> sponsors = store.querySponsors(keyword, statusFilter, sortBy);
        Sponsor editingSponsor = (editId != null && !editId.trim().isEmpty())
                ? store.findSponsorById(editId.trim())
                : null;

        double totalContributionRm = 0.0;
        int confirmedCount = 0;
        for (Sponsor s : store.getAllSponsors()) {
            totalContributionRm += s.getContributionRm();
            if ("Confirmed".equalsIgnoreCase(s.getStatus()) || "Active Partner".equalsIgnoreCase(s.getStatus())) {
                confirmedCount++;
            }
        }

        req.setAttribute("activeNav", "sponsors");
        req.setAttribute("pageTitle", "UC-05: Manage Sponsorship Directory (CRM)");
        req.setAttribute("sponsors", sponsors);
        req.setAttribute("totalSponsorCount", store.getAllSponsors().size());
        req.setAttribute("confirmedPartnerCount", confirmedCount);
        req.setAttribute("totalContributionRm", String.format("%.2f", totalContributionRm));
        req.setAttribute("filterKeyword", keyword != null ? keyword : "");
        req.setAttribute("filterStatus", statusFilter != null ? statusFilter : "ALL");
        req.setAttribute("sortBy", sortBy != null ? sortBy : "name");
        req.setAttribute("editingSponsor", editingSponsor);
        req.setAttribute("programs", store.getActive2026Programs());

        req.getRequestDispatcher("/WEB-INF/views/sponsors.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        DemoStore store = DemoStore.getInstance();
        User currentUser = (User) req.getSession().getAttribute(AuthFilter.SESSION_USER_KEY);

        if (!currentUser.isExcoOrAdmin()) {
            AuthFilter.renderAccessDenied(
                    req,
                    resp,
                    "High Committee (HIGH_COMMITTEE) or Executive Committee (COMMITTEE / EXCO)",
                    "Adding or updating CRM sponsor records requires High Committee or Executive Committee privileges."
            );
            return;
        }

        String sponsorId = trimOrEmpty(req.getParameter("sponsorId"));
        String companyName = trimOrEmpty(req.getParameter("companyName"));
        String industry = trimOrEmpty(req.getParameter("industry"));
        String tier = trimOrEmpty(req.getParameter("tier"));
        String contactPerson = trimOrEmpty(req.getParameter("contactPerson"));
        String contactEmail = trimOrEmpty(req.getParameter("contactEmail"));
        String contactPhone = trimOrEmpty(req.getParameter("contactPhone"));
        String amountStr = trimOrEmpty(req.getParameter("contributionRm"));
        String notes = trimOrEmpty(req.getParameter("contributionNotes"));
        String status = trimOrEmpty(req.getParameter("status"));
        String linkedProgram = trimOrEmpty(req.getParameter("linkedProgram"));

        if (companyName.isEmpty() || contactPerson.isEmpty()) {
            AuthFilter.setFlash(req, "warning", "Validation Check: Please provide organization name and primary contact person.");
            resp.sendRedirect(req.getContextPath() + "/uc/sponsors");
            return;
        }

        double amount = 0.0;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ignored) {
        }

        boolean isUpdate = !sponsorId.isEmpty() && store.findSponsorById(sponsorId) != null;
        Sponsor saved = store.saveOrUpdateSponsor(
                sponsorId,
                companyName,
                industry.isEmpty() ? "Corporate Partner" : industry,
                tier.isEmpty() ? "Silver" : tier,
                contactPerson,
                contactEmail.isEmpty() ? "partner@company.mock.my" : contactEmail,
                contactPhone.isEmpty() ? "+609-000-0000" : contactPhone,
                amount,
                notes.isEmpty() ? "Recorded via 30% CRM prototype form." : notes,
                status.isEmpty() ? "Prospective" : status,
                linkedProgram.isEmpty() ? "PERMATA TechFest & AI Hackathon 2026" : linkedProgram
        );

        AuthFilter.setFlash(req, "success",
                "Change successful (mock): CRM record " + (isUpdate ? "updated" : "added")
                        + " for '" + saved.getCompanyName() + "' (" + saved.getSponsorId() + ").");
        resp.sendRedirect(req.getContextPath() + "/uc/sponsors");
    }

    private static String trimOrEmpty(String s) {
        return (s == null) ? "" : s.trim();
    }
}
