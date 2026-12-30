package com.permata.dao;

import com.permata.model.RoleScope;
import com.permata.model.User;
import com.permata.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for authentication and user roster lookups against permata_db.users.
 */
public class UserDao {

    private static final String BASE_SELECT =
            "SELECT user_id, full_name, email, password_hash, faculty_program, role_code, "
                    + "club_position, scope_summary, advisor_approval_status, is_preset_demo "
                    + "FROM users ";

    /**
     * Authenticates a user by Matric/Staff ID or email and password against permata_db.users.
     * Supports SHA-256 hashed passwords (default in seed.sql) as well as plaintext fallback.
     */
    public User authenticate(String identifier, String rawPassword) throws SQLException {
        if (identifier == null || identifier.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        String key = identifier.trim();
        String sql = BASE_SELECT + "WHERE (LOWER(user_id) = LOWER(?) OR LOWER(email) = LOWER(?)) AND is_active = 1 LIMIT 1";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String storedHash = rs.getString("password_hash");
                String candidateSha256 = DbConnection.sha256Hex(rawPassword);
                boolean matches = storedHash != null
                        && (storedHash.equalsIgnoreCase(candidateSha256) || storedHash.equals(rawPassword));
                if (!matches) {
                    return null;
                }
                return mapUser(rs);
            }
        }
    }

    public User findByIdOrEmail(String identifier) throws SQLException {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        String key = identifier.trim();
        String sql = BASE_SELECT + "WHERE (LOWER(user_id) = LOWER(?) OR LOWER(email) = LOWER(?)) AND is_active = 1 LIMIT 1";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        }
    }

    public List<User> findPresetDemoUsers() throws SQLException {
        String sql = BASE_SELECT
                + "WHERE is_preset_demo = 1 AND is_active = 1 "
                + "ORDER BY FIELD(role_code, 'HIGH_COMMITTEE', 'COMMITTEE', 'MEMBER', 'CLUB_ADVISOR'), user_id ASC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        }
        return list;
    }

    public User findPresetUserByRole(String roleCode) throws SQLException {
        String normalized = RoleScope.normalizeRoleCode(roleCode);
        String sql = BASE_SELECT
                + "WHERE role_code = ? AND is_active = 1 "
                + "ORDER BY is_preset_demo DESC, user_id ASC LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, normalized);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        }
    }

    public List<User> findAllActiveUsers() throws SQLException {
        String sql = BASE_SELECT + "WHERE is_active = 1 ORDER BY full_name ASC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        }
        return list;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getString("user_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                null,
                rs.getString("faculty_program"),
                RoleScope.normalizeRoleCode(rs.getString("role_code")),
                rs.getString("club_position"),
                rs.getString("scope_summary"),
                rs.getString("advisor_approval_status"),
                rs.getBoolean("is_preset_demo")
        );
    }
}
