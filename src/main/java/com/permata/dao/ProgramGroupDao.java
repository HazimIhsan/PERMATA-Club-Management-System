package com.permata.dao;

import com.permata.model.ProgramGroup;
import com.permata.util.DbConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Program Groups and Program Workspaces
 * (role assignments, tasks + progress recalculation, updates, and parent_group_id lineage).
 */
public class ProgramGroupDao {

    public List<ProgramGroup> findAllProgramGroups() throws SQLException {
        String sql = "SELECT pg.group_id, pg.group_name, pg.edition_year, pg.parent_group_id, "
                + "parent.group_name AS parent_group_name, p.program_id, "
                + "pg.lead_director, pg.progress_percent, pg.workspace_status "
                + "FROM program_groups pg "
                + "LEFT JOIN program_groups parent ON pg.parent_group_id = parent.group_id "
                + "LEFT JOIN programs p ON p.program_group_id = pg.group_id "
                + "ORDER BY pg.edition_year DESC, pg.group_id DESC";

        List<ProgramGroup> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapGroupHeader(rs));
            }
        }
        return list;
    }

    public List<ProgramGroup> findBranchableProgramGroups() throws SQLException {
        String sql = "SELECT pg.group_id, pg.group_name, pg.edition_year, pg.parent_group_id, "
                + "parent.group_name AS parent_group_name, p.program_id, "
                + "pg.lead_director, pg.progress_percent, pg.workspace_status "
                + "FROM program_groups pg "
                + "LEFT JOIN program_groups parent ON pg.parent_group_id = parent.group_id "
                + "LEFT JOIN programs p ON p.program_group_id = pg.group_id "
                + "ORDER BY pg.edition_year ASC, pg.group_id ASC";

        List<ProgramGroup> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapGroupHeader(rs));
            }
        }
        return list;
    }

    public int countProgramGroups() throws SQLException {
        String sql = "SELECT COUNT(*) FROM program_groups";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public ProgramGroup findProgramGroupWithDetails(String groupId) throws SQLException {
        if (groupId == null || groupId.trim().isEmpty()) {
            return null;
        }
        String headerSql = "SELECT pg.group_id, pg.group_name, pg.edition_year, pg.parent_group_id, "
                + "parent.group_name AS parent_group_name, p.program_id, "
                + "pg.lead_director, pg.progress_percent, pg.workspace_status "
                + "FROM program_groups pg "
                + "LEFT JOIN program_groups parent ON pg.parent_group_id = parent.group_id "
                + "LEFT JOIN programs p ON p.program_group_id = pg.group_id "
                + "WHERE pg.group_id = ?";

        try (Connection conn = DbConnection.getConnection()) {
            ProgramGroup group;
            try (PreparedStatement ps = conn.prepareStatement(headerSql)) {
                ps.setString(1, groupId.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    group = mapGroupHeader(rs);
                }
            }

            loadWorkspaceRoles(conn, group);
            loadWorkspaceTasks(conn, group);
            loadWorkspaceUpdates(conn, group);
            return group;
        }
    }

    public boolean addWorkspaceRole(String groupId, String userId, String programRole, String permissionScope)
            throws SQLException {
        String sql = "INSERT INTO program_workspace_roles (group_id, user_id, program_role, permission_scope) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE permission_scope = VALUES(permission_scope)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, groupId);
            ps.setString(2, userId);
            ps.setString(3, programRole);
            ps.setString(4, permissionScope);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean addWorkspaceTask(String groupId, String taskTitle, String assignedRole,
                                    LocalDate dueDate, String initialStatus) throws SQLException {
        String cleanStatus = normalizeTaskStatus(initialStatus);
        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String taskId = generateNextTaskId(conn);
                String insertSql = "INSERT INTO program_workspace_tasks "
                        + "(task_id, group_id, task_title, assigned_role, due_date, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, taskId);
                    ps.setString(2, groupId);
                    ps.setString(3, taskTitle);
                    ps.setString(4, assignedRole);
                    ps.setDate(5, Date.valueOf(dueDate));
                    ps.setString(6, cleanStatus);
                    ps.executeUpdate();
                }

                recalculateAndPersistProgress(conn, groupId);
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

    public boolean updateWorkspaceTaskStatus(String groupId, String taskId, String newStatus) throws SQLException {
        String cleanStatus = normalizeTaskStatus(newStatus);
        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE program_workspace_tasks SET status = ? WHERE task_id = ? AND group_id = ?";
                int updated;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, cleanStatus);
                    ps.setString(2, taskId);
                    ps.setString(3, groupId);
                    updated = ps.executeUpdate();
                }
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }
                recalculateAndPersistProgress(conn, groupId);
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

    public boolean addWorkspaceUpdate(String groupId, String authorId, String authorName,
                                      String message, String attachmentName) throws SQLException {
        String sql = "INSERT INTO program_workspace_updates "
                + "(group_id, author_id, author_name, message, attachment_name) VALUES (?, ?, ?, ?, ?)";
        String cleanAttachment = (attachmentName == null || attachmentName.trim().isEmpty())
                ? "None"
                : attachmentName.trim();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, groupId);
            ps.setString(2, authorId);
            ps.setString(3, authorName);
            ps.setString(4, message);
            ps.setString(5, cleanAttachment);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Recalculates workspace completion percentage across all tasks for groupId
     * (Completed = 100, In Progress = 50, Pending = 0) and persists it to program_groups.
     */
    public static int recalculateAndPersistProgress(Connection conn, String groupId) throws SQLException {
        String selectTasks = "SELECT status FROM program_workspace_tasks WHERE group_id = ?";
        int totalTasks = 0;
        int totalScore = 0;
        try (PreparedStatement ps = conn.prepareStatement(selectTasks)) {
            ps.setString(1, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totalTasks++;
                    String st = rs.getString("status");
                    if ("Completed".equalsIgnoreCase(st)) {
                        totalScore += 100;
                    } else if ("In Progress".equalsIgnoreCase(st)) {
                        totalScore += 50;
                    }
                }
            }
        }

        int progress = (totalTasks == 0) ? 0 : Math.min(100, Math.round((float) totalScore / totalTasks));
        String updateGroup = "UPDATE program_groups SET progress_percent = ? WHERE group_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(updateGroup)) {
            ps.setInt(1, progress);
            ps.setString(2, groupId);
            ps.executeUpdate();
        }
        return progress;
    }

    static String generateNextTaskId(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM program_workspace_tasks";
        int seq = 2700;
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                seq = 2700 + rs.getInt(1) + 1;
            }
        }
        String checkSql = "SELECT 1 FROM program_workspace_tasks WHERE task_id = ?";
        while (true) {
            String candidate = "TSK-" + seq;
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return candidate;
                    }
                }
            }
            seq++;
        }
    }

    private void loadWorkspaceRoles(Connection conn, ProgramGroup group) throws SQLException {
        String sql = "SELECT r.user_id, u.full_name, r.program_role, r.permission_scope "
                + "FROM program_workspace_roles r "
                + "JOIN users u ON u.user_id = r.user_id "
                + "WHERE r.group_id = ? ORDER BY r.assignment_id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, group.getGroupId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    group.getRoleAssignments().add(new ProgramGroup.WorkspaceRoleAssignment(
                            rs.getString("user_id"),
                            rs.getString("full_name"),
                            rs.getString("program_role"),
                            rs.getString("permission_scope")
                    ));
                }
            }
        }
    }

    private void loadWorkspaceTasks(Connection conn, ProgramGroup group) throws SQLException {
        String sql = "SELECT task_id, task_title, assigned_role, DATE_FORMAT(due_date, '%Y-%m-%d') AS due_str, status "
                + "FROM program_workspace_tasks WHERE group_id = ? ORDER BY due_date ASC, task_id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, group.getGroupId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    group.getTasks().add(new ProgramGroup.WorkspaceTask(
                            rs.getString("task_id"),
                            rs.getString("task_title"),
                            rs.getString("assigned_role"),
                            rs.getString("due_str"),
                            rs.getString("status")
                    ));
                }
            }
        }
    }

    private void loadWorkspaceUpdates(Connection conn, ProgramGroup group) throws SQLException {
        String sql = "SELECT DATE_FORMAT(posted_at, '%Y-%m-%d %H:%i') AS posted_str, "
                + "author_name, message, attachment_name "
                + "FROM program_workspace_updates WHERE group_id = ? "
                + "ORDER BY posted_at DESC, update_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, group.getGroupId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    group.getUpdates().add(new ProgramGroup.WorkspaceUpdate(
                            rs.getString("posted_str"),
                            rs.getString("author_name"),
                            rs.getString("message"),
                            rs.getString("attachment_name")
                    ));
                }
            }
        }
    }

    private ProgramGroup mapGroupHeader(ResultSet rs) throws SQLException {
        String parentId = rs.getString("parent_group_id");
        String parentName = rs.getString("parent_group_name");
        String branchedLabel = null;
        if (parentId != null && !parentId.trim().isEmpty()) {
            branchedLabel = (parentName != null && !parentName.trim().isEmpty())
                    ? parentName + " (" + parentId + ")"
                    : parentId;
        }
        return new ProgramGroup(
                rs.getString("group_id"),
                rs.getString("group_name"),
                rs.getString("program_id"),
                rs.getInt("edition_year"),
                parentId,
                branchedLabel,
                rs.getString("lead_director"),
                rs.getInt("progress_percent"),
                rs.getString("workspace_status")
        );
    }

    private String normalizeTaskStatus(String status) {
        if ("Completed".equalsIgnoreCase(status)) {
            return "Completed";
        }
        if ("In Progress".equalsIgnoreCase(status)) {
            return "In Progress";
        }
        return "Pending";
    }

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }
}
