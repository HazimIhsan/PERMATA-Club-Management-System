package com.permata.dao;

import com.permata.model.Program;
import com.permata.model.ProgramGroup;
import com.permata.model.ProposalReview;
import com.permata.model.User;
import com.permata.util.DbConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Programs, Year-to-Year Workspace Branching,
 * and Club Advisor Proposal Approval / Rejection persistence in permata_db.
 */
public class ProgramDao {

    private static final String BASE_SELECT =
            "SELECT program_id, program_group_id, prior_program_group_id, title, edition_year, "
                    + "DATE_FORMAT(event_date, '%Y-%m-%d') AS event_date_str, event_time, venue, objectives, "
                    + "budget_rm, capacity, registered_count, repeating_annual, approval_status, "
                    + "advisor_feedback, registration_open, created_by_id, created_by_name, reviewed_by_id, "
                    + "DATE_FORMAT(reviewed_at, '%Y-%m-%d %H:%i') AS reviewed_at_str "
                    + "FROM programs ";

    public List<Program> findAllPrograms() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY edition_year DESC, event_date DESC, program_id DESC";
        List<Program> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapProgram(rs));
            }
        }
        return list;
    }

    public List<Program> findCurrentPrograms() throws SQLException {
        String sql = BASE_SELECT + "WHERE edition_year >= 2026 ORDER BY event_date ASC, program_id DESC";
        List<Program> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapProgram(rs));
            }
        }
        return list;
    }

    /**
     * Strictly returns ONLY approved and open programs for UC-03 Member Registration.
     */
    public List<Program> findRegistrablePrograms() throws SQLException {
        String sql = BASE_SELECT
                + "WHERE approval_status = 'Approved' AND registration_open = 1 "
                + "ORDER BY event_date ASC, program_id ASC";
        List<Program> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapProgram(rs));
            }
        }
        return list;
    }

    public List<Program> findProgramsForAdvisorReview(String statusFilter) throws SQLException {
        boolean filterSpecific = statusFilter != null && !statusFilter.trim().isEmpty()
                && !"ALL".equalsIgnoreCase(statusFilter.trim());
        String sql = BASE_SELECT
                + (filterSpecific ? "WHERE approval_status = ? " : "WHERE edition_year >= 2026 ")
                + "ORDER BY CASE WHEN approval_status = 'Pending Advisor Approval' THEN 0 "
                + "WHEN approval_status = 'Rejected' THEN 1 ELSE 2 END, updated_at DESC, program_id DESC";

        List<Program> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterSpecific) {
                ps.setString(1, statusFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProgram(rs));
                }
            }
        }
        return list;
    }

    public Program findProgramById(String programId) throws SQLException {
        if (programId == null || programId.trim().isEmpty()) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE program_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, programId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProgram(rs) : null;
            }
        }
    }

    public Program findProgramByGroupId(String groupId) throws SQLException {
        if (groupId == null || groupId.trim().isEmpty()) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE program_group_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, groupId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProgram(rs) : null;
            }
        }
    }

    public List<ProposalReview> findProposalHistoryForProgram(String programId) throws SQLException {
        String sql = "SELECT pp.proposal_id, pp.program_id, p.title AS program_title, "
                + "pp.submitted_by_id, pp.submitted_by_name, "
                + "DATE_FORMAT(pp.submitted_at, '%Y-%m-%d %H:%i') AS submitted_at_str, "
                + "pp.decision_status, pp.reviewed_by_id, pp.reviewer_name, pp.rejection_reason, "
                + "DATE_FORMAT(pp.reviewed_at, '%Y-%m-%d %H:%i') AS reviewed_at_str "
                + "FROM program_proposals pp "
                + "JOIN programs p ON p.program_id = pp.program_id "
                + "WHERE pp.program_id = ? "
                + "ORDER BY pp.proposal_id DESC";
        List<ProposalReview> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProposalReview pr = new ProposalReview();
                    pr.setProposalId(rs.getInt("proposal_id"));
                    pr.setProgramId(rs.getString("program_id"));
                    pr.setProgramTitle(rs.getString("program_title"));
                    pr.setSubmittedById(rs.getString("submitted_by_id"));
                    pr.setSubmittedByName(rs.getString("submitted_by_name"));
                    pr.setSubmittedAt(rs.getString("submitted_at_str"));
                    pr.setDecisionStatus(rs.getString("decision_status"));
                    pr.setReviewedById(rs.getString("reviewed_by_id"));
                    pr.setReviewerName(rs.getString("reviewer_name"));
                    pr.setRejectionReason(rs.getString("rejection_reason"));
                    pr.setReviewedAt(rs.getString("reviewed_at_str"));
                    list.add(pr);
                }
            }
        }
        return list;
    }

    /**
     * Creates a new Program Proposal, initializes its dedicated Program Group workspace
     * (optionally linked to parent_group_id), starter tasks, and proposal submission record
     * inside a single JDBC transaction.
     */
    public Program createProgramProposal(String title, LocalDate eventDate, String eventTime,
                                         String venue, String objectives, double budgetRm, int capacity,
                                         boolean repeatingAnnual, String parentGroupId, User creator)
            throws SQLException {

        int editionYear = eventDate.getYear();
        String cleanTime = (eventTime == null || eventTime.trim().isEmpty())
                ? "09:00 AM - 05:00 PM"
                : eventTime.trim();

        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String validParentId = null;
                String parentGroupName = null;
                if (repeatingAnnual && parentGroupId != null && !parentGroupId.trim().isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT group_id, group_name FROM program_groups WHERE group_id = ?")) {
                        ps.setString(1, parentGroupId.trim());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                validParentId = rs.getString("group_id");
                                parentGroupName = rs.getString("group_name");
                            }
                        }
                    }
                }

                String suffix = generateNextYearSequence(conn, editionYear);
                String grpId = "PG-" + editionYear + "-" + suffix;
                String prgId = "PRG-" + editionYear + "-" + suffix;

                String insertGroupSql = "INSERT INTO program_groups "
                        + "(group_id, group_name, edition_year, parent_group_id, lead_director, progress_percent, workspace_status, created_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertGroupSql)) {
                    ps.setString(1, grpId);
                    ps.setString(2, title);
                    ps.setInt(3, editionYear);
                    ps.setString(4, validParentId);
                    ps.setString(5, creator.getFullName());
                    ps.setInt(6, 25);
                    ps.setString(7, "Awaiting Advisor Approval");
                    ps.setString(8, creator.getUserId());
                    ps.executeUpdate();
                }

                String insertProgSql = "INSERT INTO programs "
                        + "(program_id, program_group_id, prior_program_group_id, title, edition_year, "
                        + "event_date, event_time, venue, objectives, budget_rm, capacity, registered_count, "
                        + "repeating_annual, approval_status, advisor_feedback, registration_open, created_by_id, created_by_name) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, 'Pending Advisor Approval', ?, 0, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertProgSql)) {
                    ps.setString(1, prgId);
                    ps.setString(2, grpId);
                    ps.setString(3, validParentId);
                    ps.setString(4, title);
                    ps.setInt(5, editionYear);
                    ps.setDate(6, Date.valueOf(eventDate));
                    ps.setString(7, cleanTime);
                    ps.setString(8, venue);
                    ps.setString(9, objectives);
                    ps.setBigDecimal(10, BigDecimal.valueOf(budgetRm));
                    ps.setInt(11, capacity);
                    ps.setBoolean(12, validParentId != null);
                    ps.setString(13, "Submitted to Club Advisor for proposal review.");
                    ps.setString(14, creator.getUserId());
                    ps.setString(15, creator.getFullName());
                    ps.executeUpdate();
                }

                // Seed creator as Program Director in workspace roles
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_roles (group_id, user_id, program_role, permission_scope) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, grpId);
                    ps.setString(2, creator.getUserId());
                    ps.setString(3, "Program Director");
                    ps.setString(4, "Full Workspace & Proposal Management Scope");
                    ps.executeUpdate();
                }

                // Seed starter tasks & recalculate progress
                String task1Id = ProgramGroupDao.generateNextTaskId(conn);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_tasks (task_id, group_id, task_title, assigned_role, due_date, status) VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, task1Id);
                    ps.setString(2, grpId);
                    ps.setString(3, "Obtain Club Advisor Proposal Approval");
                    ps.setString(4, "Program Director");
                    ps.setDate(5, Date.valueOf(eventDate));
                    ps.setString(6, "In Progress");
                    ps.executeUpdate();
                }
                String task2Id = ProgramGroupDao.generateNextTaskId(conn);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_tasks (task_id, group_id, task_title, assigned_role, due_date, status) VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, task2Id);
                    ps.setString(2, grpId);
                    ps.setString(3, "Confirm Venue Booking & Safety Logistics");
                    ps.setString(4, "Logistics Lead");
                    ps.setDate(5, Date.valueOf(eventDate));
                    ps.setString(6, "Pending");
                    ps.executeUpdate();
                }
                ProgramGroupDao.recalculateAndPersistProgress(conn, grpId);

                // Seed initial workspace update log
                String initMessage = (validParentId != null)
                        ? "Initialized workspace referencing prior program group " + parentGroupName + " (" + validParentId + ")."
                        : "Created new Program Group workspace and submitted program proposal for Club Advisor review.";
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_updates (group_id, author_id, author_name, message, attachment_name) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, grpId);
                    ps.setString(2, creator.getUserId());
                    ps.setString(3, creator.getFullName());
                    ps.setString(4, initMessage);
                    ps.setString(5, validParentId != null ? "Parent_Ref_" + validParentId : "Program_Proposal_Draft.pdf");
                    ps.executeUpdate();
                }

                // Insert proposal submission record for Club Advisor review queue
                insertProposalSubmission(conn, prgId, creator);

                conn.commit();
                return findProgramById(prgId);
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(origAuto);
            }
        }
    }

    /**
     * Updates an existing Program (and synced Program Group title/year).
     * Validates that capacity is never reduced below already confirmed registrations,
     * prevents opening registration unless approved, and supports resubmitting edited proposals.
     */
    public void updateProgram(String programId, String title, LocalDate eventDate, String eventTime,
                              String venue, String objectives, double budgetRm, int capacity,
                              boolean registrationOpenRequested, boolean resubmitToAdvisor, User actor)
            throws SQLException {

        String cleanTime = (eventTime == null || eventTime.trim().isEmpty())
                ? "09:00 AM - 05:00 PM"
                : eventTime.trim();

        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String groupId;
                int registeredCount;
                String currentStatus;
                String currentFeedback;

                String lockSql = "SELECT program_group_id, registered_count, approval_status, advisor_feedback "
                        + "FROM programs WHERE program_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setString(1, programId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Program not found: " + programId);
                        }
                        groupId = rs.getString("program_group_id");
                        registeredCount = rs.getInt("registered_count");
                        currentStatus = rs.getString("approval_status");
                        currentFeedback = rs.getString("advisor_feedback");
                    }
                }

                if (capacity < registeredCount) {
                    throw new IllegalArgumentException(
                            "Participant capacity (" + capacity + ") cannot be lower than current confirmed registrations ("
                                    + registeredCount + ").");
                }

                String nextStatus = currentStatus;
                String nextFeedback = currentFeedback;
                boolean nextRegOpen;

                if (resubmitToAdvisor && !"Approved".equalsIgnoreCase(currentStatus)) {
                    nextStatus = "Pending Advisor Approval";
                    nextFeedback = "Updated by " + actor.getFullName() + " and resubmitted for Club Advisor review.";
                    nextRegOpen = false;
                    insertProposalSubmission(conn, programId, actor);
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE program_groups SET workspace_status = 'Awaiting Advisor Approval' WHERE group_id = ?")) {
                        ps.setString(1, groupId);
                        ps.executeUpdate();
                    }
                } else if ("Approved".equalsIgnoreCase(currentStatus)) {
                    nextRegOpen = registrationOpenRequested;
                } else {
                    nextRegOpen = false;
                }

                String updateProgSql = "UPDATE programs SET title = ?, edition_year = ?, event_date = ?, "
                        + "event_time = ?, venue = ?, objectives = ?, budget_rm = ?, capacity = ?, "
                        + "approval_status = ?, advisor_feedback = ?, registration_open = ? "
                        + "WHERE program_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateProgSql)) {
                    ps.setString(1, title);
                    ps.setInt(2, eventDate.getYear());
                    ps.setDate(3, Date.valueOf(eventDate));
                    ps.setString(4, cleanTime);
                    ps.setString(5, venue);
                    ps.setString(6, objectives);
                    ps.setBigDecimal(7, BigDecimal.valueOf(budgetRm));
                    ps.setInt(8, capacity);
                    ps.setString(9, nextStatus);
                    ps.setString(10, nextFeedback);
                    ps.setBoolean(11, nextRegOpen);
                    ps.setString(12, programId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE program_groups SET group_name = ?, edition_year = ? WHERE group_id = ?")) {
                    ps.setString(1, title);
                    ps.setInt(2, eventDate.getYear());
                    ps.setString(3, groupId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_updates (group_id, author_id, author_name, message, attachment_name) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, groupId);
                    ps.setString(2, actor.getUserId());
                    ps.setString(3, actor.getFullName());
                    ps.setString(4, "Updated program details (Date: " + eventDate + ", Venue: " + venue
                            + ", Capacity: " + capacity + ", Registration Open: " + (nextRegOpen ? "Yes" : "No") + ").");
                    ps.setString(5, "Program_Revision_Log");
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(origAuto);
            }
        }
    }

    /**
     * Branches a new annual Program Group and Program Proposal from an existing past Program Group
     * via parent_group_id inside a single JDBC transaction.
     */
    public ProgramGroup branchFromPastGroup(String parentGroupId, String newEditionTitle,
                                            LocalDate eventDate, String venue,
                                            double budgetRm, int capacity, User actor) throws SQLException {

        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String parentName;
                int parentYear;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT group_name, edition_year FROM program_groups WHERE group_id = ?")) {
                    ps.setString(1, parentGroupId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return null;
                        }
                        parentName = rs.getString("group_name");
                        parentYear = rs.getInt("edition_year");
                    }
                }

                // Pull default venue / objectives / budget / capacity from parent program if available
                String defaultVenue = "Sultan Mizan Hall, FSKM UMT";
                String defaultObjectives = "Annual edition branched from " + parentName + " (" + parentGroupId
                        + ") to preserve institutional continuity and past handover records.";
                double defaultBudget = 3000.00;
                int defaultCapacity = 80;

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT venue, objectives, budget_rm, capacity FROM programs WHERE program_group_id = ? LIMIT 1")) {
                    ps.setString(1, parentGroupId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            defaultVenue = rs.getString("venue");
                            defaultBudget = rs.getDouble("budget_rm");
                            defaultCapacity = rs.getInt("capacity");
                        }
                    }
                }

                int targetYear = (eventDate != null) ? eventDate.getYear() : Math.max(2026, parentYear + 1);
                LocalDate finalDate = (eventDate != null) ? eventDate : LocalDate.of(targetYear, 12, 12);
                String finalTitle = (newEditionTitle != null && !newEditionTitle.trim().isEmpty())
                        ? newEditionTitle.trim()
                        : parentName.replace(String.valueOf(parentYear), String.valueOf(targetYear))
                        + (parentName.contains(String.valueOf(parentYear)) ? "" : " (" + targetYear + " Edition)");
                String finalVenue = (venue != null && !venue.trim().isEmpty()) ? venue.trim() : defaultVenue;
                double finalBudget = (budgetRm >= 0) ? budgetRm : defaultBudget;
                int finalCapacity = (capacity >= 1) ? capacity : defaultCapacity;

                String suffix = generateNextYearSequence(conn, targetYear);
                String grpId = "PG-" + targetYear + "-" + suffix;
                String prgId = "PRG-" + targetYear + "-" + suffix;
                String parentLabel = parentName + " (" + parentGroupId + ")";

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_groups (group_id, group_name, edition_year, parent_group_id, lead_director, progress_percent, workspace_status, created_by) "
                                + "VALUES (?, ?, ?, ?, ?, 75, 'Awaiting Advisor Approval', ?)")) {
                    ps.setString(1, grpId);
                    ps.setString(2, finalTitle);
                    ps.setInt(3, targetYear);
                    ps.setString(4, parentGroupId);
                    ps.setString(5, actor.getFullName());
                    ps.setString(6, actor.getUserId());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO programs (program_id, program_group_id, prior_program_group_id, title, edition_year, "
                                + "event_date, event_time, venue, objectives, budget_rm, capacity, registered_count, "
                                + "repeating_annual, approval_status, advisor_feedback, registration_open, created_by_id, created_by_name) "
                                + "VALUES (?, ?, ?, ?, ?, ?, '09:00 AM - 05:00 PM', ?, ?, ?, ?, 0, 1, 'Pending Advisor Approval', ?, 0, ?, ?)")) {
                    ps.setString(1, prgId);
                    ps.setString(2, grpId);
                    ps.setString(3, parentGroupId);
                    ps.setString(4, finalTitle);
                    ps.setInt(5, targetYear);
                    ps.setDate(6, Date.valueOf(finalDate));
                    ps.setString(7, finalVenue);
                    ps.setString(8, defaultObjectives);
                    ps.setBigDecimal(9, BigDecimal.valueOf(finalBudget));
                    ps.setInt(10, finalCapacity);
                    ps.setString(11, "Branched from " + parentLabel + " — awaiting Club Advisor proposal approval.");
                    ps.setString(12, actor.getUserId());
                    ps.setString(13, actor.getFullName());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_roles (group_id, user_id, program_role, permission_scope) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, grpId);
                    ps.setString(2, actor.getUserId());
                    ps.setString(3, "Program Director (" + targetYear + ")");
                    ps.setString(4, "Full Branched Workspace & Inherited Reference Scope");
                    ps.executeUpdate();
                }

                String t1 = ProgramGroupDao.generateNextTaskId(conn);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_tasks (task_id, group_id, task_title, assigned_role, due_date, status) VALUES (?, ?, ?, ?, ?, 'Completed')")) {
                    ps.setString(1, t1);
                    ps.setString(2, grpId);
                    ps.setString(3, "Review Prior Edition Post-Mortem & Handover Kit (" + parentGroupId + ")");
                    ps.setString(4, "Program Director (" + targetYear + ")");
                    ps.setDate(5, Date.valueOf(finalDate));
                    ps.executeUpdate();
                }

                String t2 = ProgramGroupDao.generateNextTaskId(conn);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_tasks (task_id, group_id, task_title, assigned_role, due_date, status) VALUES (?, ?, ?, ?, ?, 'In Progress')")) {
                    ps.setString(1, t2);
                    ps.setString(2, grpId);
                    ps.setString(3, "Submit Updated " + targetYear + " Program Proposal to Club Advisor");
                    ps.setString(4, "Program Secretary");
                    ps.setDate(5, Date.valueOf(finalDate));
                    ps.executeUpdate();
                }
                int progress = ProgramGroupDao.recalculateAndPersistProgress(conn, grpId);

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_updates (group_id, author_id, author_name, message, attachment_name) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, grpId);
                    ps.setString(2, actor.getUserId());
                    ps.setString(3, actor.getFullName());
                    ps.setString(4, "Branched new workspace from " + parentLabel + ". Linked archived checklists and post-mortem records.");
                    ps.setString(5, "Linked_Archive_" + parentGroupId + ".pdf");
                    ps.executeUpdate();
                }

                insertProposalSubmission(conn, prgId, actor);

                conn.commit();
                return new ProgramGroup(grpId, finalTitle, prgId, targetYear, parentGroupId, parentLabel,
                        actor.getFullName(), progress, "Awaiting Advisor Approval");
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(origAuto);
            }
        }
    }

    /**
     * Records a Club Advisor Approve or Reject decision (with optional rejection reason / remarks)
     * atomically across programs, program_groups, program_proposals, and program_workspace_updates.
     * Approved programs automatically open for member registration; rejected programs close registration.
     */
    public boolean reviewProgramProposal(String programId, boolean approve, String reviewComment, User advisor)
            throws SQLException {

        String cleanComment = (reviewComment == null) ? "" : reviewComment.trim();
        String finalFeedback;
        if (approve) {
            finalFeedback = cleanComment.isEmpty()
                    ? "Approved by Club Advisor (" + advisor.getFullName() + "). Open for member registration."
                    : cleanComment;
        } else {
            finalFeedback = cleanComment.isEmpty()
                    ? "Rejected by Club Advisor (" + advisor.getFullName() + "). Please revise proposal details and resubmit."
                    : cleanComment;
        }

        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String groupId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT program_group_id FROM programs WHERE program_id = ? FOR UPDATE")) {
                    ps.setString(1, programId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        groupId = rs.getString("program_group_id");
                    }
                }

                String decisionStatus = approve ? "Approved" : "Rejected";
                String workspaceStatus = approve ? "Active Workspace" : "Revision Required";

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE programs SET approval_status = ?, advisor_feedback = ?, registration_open = ?, "
                                + "reviewed_by_id = ?, reviewed_at = CURRENT_TIMESTAMP WHERE program_id = ?")) {
                    ps.setString(1, decisionStatus);
                    ps.setString(2, finalFeedback);
                    ps.setBoolean(3, approve);
                    ps.setString(4, advisor.getUserId());
                    ps.setString(5, programId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE program_groups SET workspace_status = ? WHERE group_id = ?")) {
                    ps.setString(1, workspaceStatus);
                    ps.setString(2, groupId);
                    ps.executeUpdate();
                }

                // Update latest pending proposal record if present; otherwise append a new review record
                Integer pendingProposalId = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT proposal_id FROM program_proposals WHERE program_id = ? "
                                + "AND decision_status = 'Pending Advisor Approval' ORDER BY proposal_id DESC LIMIT 1")) {
                    ps.setString(1, programId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            pendingProposalId = rs.getInt("proposal_id");
                        }
                    }
                }

                if (pendingProposalId != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE program_proposals SET decision_status = ?, reviewed_by_id = ?, "
                                    + "reviewer_name = ?, rejection_reason = ?, reviewed_at = CURRENT_TIMESTAMP "
                                    + "WHERE proposal_id = ?")) {
                        ps.setString(1, decisionStatus);
                        ps.setString(2, advisor.getUserId());
                        ps.setString(3, advisor.getFullName());
                        ps.setString(4, finalFeedback);
                        ps.setInt(5, pendingProposalId);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO program_proposals (program_id, submitted_by_id, submitted_by_name, "
                                    + "decision_status, reviewed_by_id, reviewer_name, rejection_reason, reviewed_at) "
                                    + "VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)")) {
                        ps.setString(1, programId);
                        ps.setString(2, advisor.getUserId());
                        ps.setString(3, "Committee Proposal");
                        ps.setString(4, decisionStatus);
                        ps.setString(5, advisor.getUserId());
                        ps.setString(6, advisor.getFullName());
                        ps.setString(7, finalFeedback);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO program_workspace_updates (group_id, author_id, author_name, message, attachment_name) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, groupId);
                    ps.setString(2, advisor.getUserId());
                    ps.setString(3, advisor.getFullName() + " (Club Advisor)");
                    ps.setString(4, "Club Advisor Decision [" + decisionStatus + "]: " + finalFeedback);
                    ps.setString(5, "Advisor_Review_Decision");
                    ps.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(origAuto);
            }
        }
    }

    private void insertProposalSubmission(Connection conn, String programId, User submitter) throws SQLException {
        String sql = "INSERT INTO program_proposals "
                + "(program_id, submitted_by_id, submitted_by_name, decision_status) "
                + "VALUES (?, ?, ?, 'Pending Advisor Approval')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, programId);
            ps.setString(2, submitter.getUserId());
            ps.setString(3, submitter.getFullName());
            ps.executeUpdate();
        }
    }

    private String generateNextYearSequence(Connection conn, int year) throws SQLException {
        int seq = 1;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM program_groups WHERE edition_year = ?")) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    seq = rs.getInt(1) + 1;
                }
            }
        }
        String checkGroup = "SELECT 1 FROM program_groups WHERE group_id = ?";
        String checkProg = "SELECT 1 FROM programs WHERE program_id = ?";
        while (true) {
            String suffix = String.format("%02d", seq);
            boolean exists = false;
            try (PreparedStatement ps = conn.prepareStatement(checkGroup)) {
                ps.setString(1, "PG-" + year + "-" + suffix);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        exists = true;
                    }
                }
            }
            if (!exists) {
                try (PreparedStatement ps = conn.prepareStatement(checkProg)) {
                    ps.setString(1, "PRG-" + year + "-" + suffix);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            exists = true;
                        }
                    }
                }
            }
            if (!exists) {
                return suffix;
            }
            seq++;
        }
    }

    private Program mapProgram(ResultSet rs) throws SQLException {
        Program p = new Program(
                rs.getString("program_id"),
                rs.getString("title"),
                rs.getInt("edition_year"),
                rs.getString("event_date_str"),
                rs.getString("event_time"),
                rs.getString("venue"),
                rs.getString("objectives"),
                rs.getDouble("budget_rm"),
                rs.getInt("capacity"),
                rs.getInt("registered_count"),
                rs.getBoolean("repeating_annual"),
                rs.getString("prior_program_group_id"),
                rs.getString("program_group_id"),
                rs.getString("approval_status"),
                rs.getString("advisor_feedback"),
                rs.getBoolean("registration_open"),
                rs.getString("created_by_name")
        );
        p.setCreatedById(rs.getString("created_by_id"));
        p.setReviewedById(rs.getString("reviewed_by_id"));
        p.setReviewedAt(rs.getString("reviewed_at_str"));
        return p;
    }

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }
}
