package com.permata.dao;

import com.permata.model.Registration;
import com.permata.model.User;
import com.permata.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * JDBC Data Access Object for UC-03 Member Program Registrations.
 * Wraps registration and cancellation inside explicit JDBC transactions
 * (setAutoCommit(false) + SELECT ... FOR UPDATE + rollback on error)
 * to eliminate race conditions, duplicate registrations, and negative slot counts.
 */
public class RegistrationDao {

    public List<Registration> findRegistrationsForUser(String userId) throws SQLException {
        String sql = "SELECT r.registration_id, r.program_id, p.title AS program_title, "
                + "DATE_FORMAT(p.event_date, '%Y-%m-%d') AS event_date_str, p.venue, "
                + "r.user_id, u.full_name, "
                + "DATE_FORMAT(r.registered_at, '%Y-%m-%d %H:%i') AS reg_at_str, r.status "
                + "FROM registrations r "
                + "JOIN programs p ON p.program_id = r.program_id "
                + "JOIN users u ON u.user_id = r.user_id "
                + "WHERE r.user_id = ? AND r.status = 'Confirmed' "
                + "ORDER BY r.registered_at DESC";

        List<Registration> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Registration reg = new Registration(
                            rs.getString("registration_id"),
                            rs.getString("program_id"),
                            rs.getString("program_title"),
                            rs.getString("user_id"),
                            rs.getString("full_name"),
                            rs.getString("reg_at_str"),
                            rs.getString("status")
                    );
                    reg.setEventDate(rs.getString("event_date_str"));
                    reg.setVenue(rs.getString("venue"));
                    list.add(reg);
                }
            }
        }
        return list;
    }

    public Map<String, Boolean> findRegisteredProgramMapForUser(String userId) throws SQLException {
        String sql = "SELECT program_id FROM registrations WHERE user_id = ? AND status = 'Confirmed'";
        Map<String, Boolean> map = new LinkedHashMap<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("program_id"), Boolean.TRUE);
                }
            }
        }
        return map;
    }

    public int countRegistrationsForUser(String userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM registrations WHERE user_id = ? AND status = 'Confirmed'";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = executeForUser(ps, userId)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private ResultSet executeForUser(PreparedStatement ps, String userId) throws SQLException {
        ps.setString(1, userId);
        return ps.executeQuery();
    }

    /**
     * Atomically registers a logged-in user for an Approved & Open program.
     * Returns one of: "CONFIRMED", "ALREADY_REGISTERED", "NO_SLOTS", "NOT_OPEN".
     */
    public String registerUserForProgram(User user, String programId) throws SQLException {
        if (user == null || programId == null || programId.trim().isEmpty()) {
            return "NOT_OPEN";
        }
        String cleanProgramId = programId.trim();

        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                // 1. Lock the program row to serialize concurrent slot checks & updates
                int capacity;
                int registeredCount;
                String approvalStatus;
                boolean registrationOpen;

                String lockSql = "SELECT capacity, registered_count, approval_status, registration_open "
                        + "FROM programs WHERE program_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setString(1, cleanProgramId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "NOT_OPEN";
                        }
                        capacity = rs.getInt("capacity");
                        registeredCount = rs.getInt("registered_count");
                        approvalStatus = rs.getString("approval_status");
                        registrationOpen = rs.getBoolean("registration_open");
                    }
                }

                if (!"Approved".equalsIgnoreCase(approvalStatus) || !registrationOpen) {
                    conn.rollback();
                    return "NOT_OPEN";
                }

                // 2. Check existing registration while holding the lock
                String dupCheckSql = "SELECT registration_id FROM registrations WHERE program_id = ? AND user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(dupCheckSql)) {
                    ps.setString(1, cleanProgramId);
                    ps.setString(2, user.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return "ALREADY_REGISTERED";
                        }
                    }
                }

                // 3. Check remaining slot capacity
                if (registeredCount >= capacity) {
                    conn.rollback();
                    return "NO_SLOTS";
                }

                // 4. Insert registration row (protected by UNIQUE KEY uk_program_user_registration)
                String regId = "REG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                String insertSql = "INSERT INTO registrations (registration_id, program_id, user_id, status) "
                        + "VALUES (?, ?, ?, 'Confirmed')";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, regId);
                    ps.setString(2, cleanProgramId);
                    ps.setString(3, user.getUserId());
                    ps.executeUpdate();
                } catch (SQLIntegrityConstraintViolationException dupEx) {
                    rollbackQuietly(conn);
                    return "ALREADY_REGISTERED";
                } catch (SQLException sqlEx) {
                    if ("23000".equals(sqlEx.getSQLState()) || sqlEx.getErrorCode() == 1062) {
                        rollbackQuietly(conn);
                        return "ALREADY_REGISTERED";
                    }
                    throw sqlEx;
                }

                // 5. Increment registered_count with capacity guard
                String updateProgSql = "UPDATE programs SET registered_count = registered_count + 1 "
                        + "WHERE program_id = ? AND registered_count < capacity";
                try (PreparedStatement ps = conn.prepareStatement(updateProgSql)) {
                    ps.setString(1, cleanProgramId);
                    int updated = ps.executeUpdate();
                    if (updated != 1) {
                        conn.rollback();
                        return "NO_SLOTS";
                    }
                }

                conn.commit();
                return "CONFIRMED";
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(origAuto);
            }
        }
    }

    /**
     * Atomically cancels an existing registration and decrements registered_count
     * inside a JDBC transaction (preventing negative counts).
     */
    public boolean cancelRegistration(String userId, String programId) throws SQLException {
        if (userId == null || programId == null || programId.trim().isEmpty()) {
            return false;
        }
        String cleanProgramId = programId.trim();

        try (Connection conn = DbConnection.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                // 1. Lock the program row
                String lockSql = "SELECT registered_count FROM programs WHERE program_id = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setString(1, cleanProgramId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                // 2. Delete the confirmed registration row so user may re-register cleanly later
                int deleted;
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM registrations WHERE program_id = ? AND user_id = ?")) {
                    ps.setString(1, cleanProgramId);
                    ps.setString(2, userId);
                    deleted = ps.executeUpdate();
                }

                if (deleted == 0) {
                    conn.rollback();
                    return false;
                }

                // 3. Safely decrement registered_count, never allowing negative values
                String decSql = "UPDATE programs "
                        + "SET registered_count = CASE WHEN registered_count > 0 THEN registered_count - 1 ELSE 0 END "
                        + "WHERE program_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(decSql)) {
                    ps.setString(1, cleanProgramId);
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

    private void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }
}
