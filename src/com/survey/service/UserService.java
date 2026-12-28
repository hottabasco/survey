package com.survey.service;

import com.survey.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.mindrot.jbcrypt.BCrypt;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import jakarta.inject.Inject;

@ApplicationScoped
public class UserService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(UserService.class.getName());

    @Inject
    private EmailService emailService;

    public User authenticate(Integer organisationId, String accountName, String plainPassword) {
        if (organisationId == null || accountName == null || plainPassword == null) {
            return null;
        }
        String trimmedPassword = plainPassword.trim();
        if (trimmedPassword.isEmpty()) {
            return null;
        }

        String sql = "SELECT u.usr_id, u.account_name, u.first_name, u.last_name, u.role, u.password, u.status, " +
            "u.organisation_id, o.organisation_name, u.table_column_widths " +
            "FROM public.usr u " +
            "LEFT JOIN public.organisation o ON u.organisation_id = o.organisation_id " +
            "WHERE u.organisation_id = ? " +
            "AND u.account_name = ? " +
            "AND u.start_date <= CURRENT_DATE " +
            "AND (u.end_date IS NULL OR u.end_date >= CURRENT_DATE)";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, organisationId);
            ps.setString(2, accountName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (storedHash != null && BCrypt.checkpw(trimmedPassword, storedHash)) {
                        User user = new User();
                        user.setUsrId(rs.getBigDecimal("usr_id"));
                        user.setAccountName(rs.getString("account_name"));
                        user.setFirstName(rs.getString("first_name"));
                        user.setLastName(rs.getString("last_name"));
                        user.setRole(rs.getString("role"));
                        int orgId = rs.getInt("organisation_id");
                        user.setOrganisationId(rs.wasNull() ? null : orgId);
                        user.setOrganisationName(rs.getString("organisation_name"));
                        user.setStatus(rs.getString("status"));
                        user.setTableColumnWidths(rs.getString("table_column_widths"));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Authentication JDBC Error", e);
        }
        return null;
    }
    
    public List < User > findAllUsers() {
        List < User > list = new ArrayList < > ();
        String sql = "SELECT u.usr_id, u.account_name, u.first_name, u.last_name, u.role, " +
            "u.start_date, u.end_date, u.organisation_id, o.organisation_name, u.email_address, u.status " +
            "FROM public.usr u " +
            "LEFT JOIN public.organisation o ON u.organisation_id = o.organisation_id " +
            "ORDER BY u.usr_id ASC";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                User u = new User();
                u.setUsrId(rs.getBigDecimal("usr_id"));
                u.setAccountName(rs.getString("account_name"));
                u.setFirstName(rs.getString("first_name"));
                u.setLastName(rs.getString("last_name"));
                u.setRole(rs.getString("role"));
                Date sd = rs.getDate("start_date");
                u.setStartDate(sd != null ? sd.toLocalDate() : null);
                Date ed = rs.getDate("end_date");
                u.setEndDate(ed != null ? ed.toLocalDate() : null);
                int orgId = rs.getInt("organisation_id");
                u.setOrganisationId(rs.wasNull() ? null : orgId);
                u.setOrganisationName(rs.getString("organisation_name"));
                u.setEmailAddress(rs.getString("email_address"));
                u.setStatus(rs.getString("status"));
                list.add(u);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching users", e);
        }
        return list;
    }

    public void saveUser(User u) throws SQLException {
        boolean hasNewPassword = (u.getPlainPassword() != null && !u.getPlainPassword().trim().isEmpty());

        if (hasNewPassword) {
            String hashed = BCrypt.hashpw(u.getPlainPassword().trim(), BCrypt.gensalt());
            String sql = "INSERT INTO public.usr (usr_id, account_name, first_name, last_name, role, password, start_date, end_date, organisation_id, email_address, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (usr_id) DO UPDATE SET " +
                "account_name = ?, first_name = ?, last_name = ?, role = ?, password = ?, start_date = ?, end_date = ?, organisation_id = ?, email_address = ?, status = ?";

            try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                // INSERT values (1..11)
                ps.setBigDecimal(1, u.getUsrId());
                ps.setString(2, u.getAccountName().trim());
                ps.setString(3, u.getFirstName().trim());
                ps.setString(4, u.getLastName().trim());
                ps.setString(5, u.getRole());
                ps.setString(6, hashed);
                ps.setDate(7, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
                if (u.getEndDate() != null) ps.setDate(8, Date.valueOf(u.getEndDate()));
                else ps.setNull(8, Types.DATE);
                if (u.getOrganisationId() != null) ps.setInt(9, u.getOrganisationId());
                else ps.setNull(9, Types.INTEGER);
                ps.setString(10, trimOrNull(u.getEmailAddress()));
                ps.setString(11, u.getStatus() != null ? u.getStatus() : "ACTIVE");

                // ON CONFLICT DO UPDATE values (12..21)
                ps.setString(12, u.getAccountName().trim());
                ps.setString(13, u.getFirstName().trim());
                ps.setString(14, u.getLastName().trim());
                ps.setString(15, u.getRole());
                ps.setString(16, hashed);
                ps.setDate(17, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
                if (u.getEndDate() != null) ps.setDate(18, Date.valueOf(u.getEndDate()));
                else ps.setNull(18, Types.DATE);
                if (u.getOrganisationId() != null) ps.setInt(19, u.getOrganisationId());
                else ps.setNull(19, Types.INTEGER);
                ps.setString(20, trimOrNull(u.getEmailAddress()));
                ps.setString(21, u.getStatus() != null ? u.getStatus() : "ACTIVE");

                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE public.usr SET account_name = ?, first_name = ?, last_name = ?, role = ?, start_date = ?, end_date = ?, organisation_id = ?, email_address = ?, status = ? " +
                "WHERE usr_id = ?";
            try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getAccountName().trim());
                ps.setString(2, u.getFirstName().trim());
                ps.setString(3, u.getLastName().trim());
                ps.setString(4, u.getRole());
                ps.setDate(5, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
                if (u.getEndDate() != null) ps.setDate(6, Date.valueOf(u.getEndDate()));
                else ps.setNull(6, Types.DATE);
                if (u.getOrganisationId() != null) ps.setInt(7, u.getOrganisationId());
                else ps.setNull(7, Types.INTEGER);
                ps.setString(8, trimOrNull(u.getEmailAddress()));
                ps.setString(9,u.getStatus());
                ps.setBigDecimal(10, u.getUsrId());

                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new SQLException("Password is required when creating a new user.");
                }
            }
        }
    }

    public int importUsers(List < User > users) throws SQLException {
        String sql = "INSERT INTO public.usr " +
            "(account_name, first_name, last_name, role, password, start_date, end_date, organisation_id, email_address, status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for(User u: users) {
                    ps.setString(1, trimOrNull(u.getAccountName()));
                    ps.setString(2, u.getFirstName().trim());
                    ps.setString(3, u.getLastName().trim());
                    ps.setString(4, u.getRole().trim());

                    String rawPwd = u.getPlainPassword().trim();
                    String hashedPwd = (rawPwd.startsWith("$2a$") || rawPwd.startsWith("$2b$") || rawPwd.startsWith("$2y$")) ?
                        rawPwd :
                        BCrypt.hashpw(rawPwd, BCrypt.gensalt());
                    ps.setString(5, hashedPwd);

                    if(u.getStartDate() != null) {
                        ps.setDate(6, Date.valueOf(u.getStartDate()));
                    } else {
                        ps.setDate(6, Date.valueOf(LocalDate.now()));
                    }

                    if(u.getEndDate() != null) {
                        ps.setDate(7, Date.valueOf(u.getEndDate()));
                    } else {
                        ps.setNull(7, Types.DATE);
                    }

                    ps.setInt(8, u.getOrganisationId());
                    ps.setString(9, trimOrNull(u.getEmailAddress()));
                    ps.setString(10, (u.getStatus() != null && !u.getStatus().trim().isEmpty()) ? u.getStatus().trim() : "ACTIVE");
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            return users.size();
        } catch (SQLException e) {
            if(conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Rollback failed during user CSV import", ex);
                }
            }
            throw e;
        } finally {
            if(conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    logger.log(Level.WARNING, "Failed to reset/close connection", ex);
                }
            }
        }
    }

    public void requestPasswordReset(Integer organisationId, String accountName, String baseUrl) {
        if(organisationId == null || accountName == null || accountName.trim().isEmpty()) {
            return;
        }

        String lookupSql = "SELECT usr_id, first_name, email_address " +
            "FROM public.usr " +
            "WHERE organisation_id = ? " +
            "AND account_name = ? " +
            "AND start_date <= CURRENT_DATE " +
            "AND (end_date IS NULL OR end_date >= CURRENT_DATE)";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(lookupSql)) {
            ps.setInt(1, organisationId);
            ps.setString(2, accountName.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if(!rs.next()) {
                    return; // Silently return to prevent user enumeration
                }

                BigDecimal usrId = rs.getBigDecimal("usr_id");
                String firstName = rs.getString("first_name");
                String emailAddress = rs.getString("email_address");

                if(emailAddress == null || emailAddress.trim().isEmpty()) {
                    logger.log(Level.WARNING, "Password reset requested for usr_id={0}, but no email_address is set.", usrId);
                    return;
                }

                // Generate 32-byte cryptographically secure URL-safe token
                byte[] randomBytes = new byte[32];
                new SecureRandom().nextBytes(randomBytes);
                String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
                String tokenHash = sha256Hex(rawToken);
                Instant expiresAt = Instant.now().plus(30, ChronoUnit.MINUTES);

                // Invalidate any prior unused tokens for this user, then insert new token
                try (PreparedStatement invalidatePs = conn.prepareStatement(
                    "UPDATE public.password_reset_token SET used_at = CURRENT_TIMESTAMP WHERE usr_id = ? AND used_at IS NULL")) {
                    invalidatePs.setBigDecimal(1, usrId);
                    invalidatePs.executeUpdate();
                }

                String insertSql = "INSERT INTO public.password_reset_token (usr_id, token_hash, expires_at) VALUES (?, ?, ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setBigDecimal(1, usrId);
                    insertPs.setString(2, tokenHash);
                    insertPs.setTimestamp(3, Timestamp.from(expiresAt));
                    insertPs.executeUpdate();
                }

                emailService.sendPasswordResetEmail(emailAddress, firstName, rawToken, baseUrl);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error processing password reset request", e);
        }
    }

    public boolean isResetTokenValid(String rawToken) {
        if(rawToken == null || rawToken.trim().isEmpty()) {
            return false;
        }
        String tokenHash = sha256Hex(rawToken.trim());
        String sql = "SELECT 1 FROM public.password_reset_token t " +
            "JOIN public.usr u ON t.usr_id = u.usr_id " +
            "WHERE t.token_hash = ? " +
            "AND t.used_at IS NULL " +
            "AND t.expires_at > CURRENT_TIMESTAMP " +
            "AND u.start_date <= CURRENT_DATE " +
            "AND u.status = 'ACTIVE' " +
            "AND (u.end_date IS NULL OR u.end_date >= CURRENT_DATE)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error validating password reset token", e);
            return false;
        }
    }

    public boolean resetPasswordWithToken(String rawToken, String newPlainPassword) {
        if(rawToken == null || rawToken.trim().isEmpty() ||
            newPlainPassword == null || newPlainPassword.trim().length() < 8) {
            return false;
        }

        String tokenHash = sha256Hex(rawToken.trim());
        String hashedPassword = BCrypt.hashpw(newPlainPassword.trim(), BCrypt.gensalt());

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            BigDecimal usrId = null;
            String lockSql = "SELECT t.usr_id FROM public.password_reset_token t " +
                "JOIN public.usr u ON t.usr_id = u.usr_id " +
                "WHERE t.token_hash = ? " +
                "AND t.used_at IS NULL " +
                "AND t.expires_at > CURRENT_TIMESTAMP " +
                "AND u.start_date <= CURRENT_DATE " +
                "AND (u.end_date IS NULL OR u.end_date >= CURRENT_DATE) " +
                "AND u.status = 'ACTIVE' " +
                "FOR UPDATE OF t";

            try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                lockPs.setString(1, tokenHash);
                try (ResultSet rs = lockPs.executeQuery()) {
                    if(rs.next()) {
                        usrId = rs.getBigDecimal("usr_id");
                    }
                }
            }

            if(usrId == null) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement updatePwdPs = conn.prepareStatement(
                "UPDATE public.usr SET password = ? WHERE usr_id = ?")) {
                updatePwdPs.setString(1, hashedPassword);
                updatePwdPs.setBigDecimal(2, usrId);
                updatePwdPs.executeUpdate();
            }

            try (PreparedStatement markUsedPs = conn.prepareStatement(
                "UPDATE public.password_reset_token SET used_at = CURRENT_TIMESTAMP WHERE token_hash = ?")) {
                markUsedPs.setString(1, tokenHash);
                markUsedPs.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if(conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Rollback failed", ex);
                }
            }
            logger.log(Level.SEVERE, "Error resetting password with token", e);
            return false;
        } finally {
            if(conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    logger.log(Level.WARNING, "Close failed", ex);
                }
            }
        }
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
    public void requestNewAccount(User u, String baseUrl) throws SQLException {
        if (u.getPlainPassword() == null || u.getPlainPassword().trim().length() < 8) {
            throw new SQLException("Password must be at least 8 characters long.");
        }

        String hashed = BCrypt.hashpw(u.getPlainPassword().trim(), BCrypt.gensalt());
        String insertSql = "INSERT INTO public.usr " +
            "(account_name, first_name, last_name, role, password, start_date, end_date, organisation_id, email_address, status) " +
            "VALUES (?, ?, ?, ?, ?, CURRENT_DATE, NULL, ?, ?, 'REQUESTED')";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, u.getAccountName().trim());
                ps.setString(2, u.getFirstName().trim());
                ps.setString(3, u.getLastName().trim());
                ps.setString(4, u.getRole().trim());
                ps.setString(5, hashed);
                ps.setInt(6, u.getOrganisationId());
                ps.setString(7, trimOrNull(u.getEmailAddress()));
                ps.executeUpdate();
            } catch (SQLException e) {
                if ("23505".equals(e.getSQLState())) {
                    throw new SQLException("That Account Name is already registered for the selected Organisation.");
                }
                throw e;
            }

            // Notify active ADMIN users for this organisation
            String adminLookupSql = "SELECT u.first_name, u.email_address, o.organisation_name " +
                "FROM public.usr u " +
                "JOIN public.role r ON u.role = r.role_name " +
                "LEFT JOIN public.organisation o ON u.organisation_id = o.organisation_id " +
                "WHERE u.organisation_id = ? " +
                "AND r.is_admin = true " +
                "AND u.status = 'ACTIVE' " +
                "AND u.start_date <= CURRENT_DATE " +
                "AND (u.end_date IS NULL OR u.end_date >= CURRENT_DATE) " +
                "AND u.email_address IS NOT NULL " +
                "AND TRIM(u.email_address) <> ''";

            try (PreparedStatement adminPs = conn.prepareStatement(adminLookupSql)) {
                adminPs.setInt(1, u.getOrganisationId());
                try (ResultSet rs = adminPs.executeQuery()) {
                    while (rs.next()) {
                        String adminFirstName = rs.getString("first_name");
                        String adminEmail = rs.getString("email_address");
                        String orgName = rs.getString("organisation_name");
                        try {
                            emailService.sendAccountRequestNotification(adminEmail, adminFirstName, u, orgName, baseUrl);
                        } catch (Exception mailEx) {
                            logger.log(Level.WARNING, "Failed to send account request notification to " + adminEmail, mailEx);
                        }
                    }
                }
            }
        }
    }

    public boolean changePassword(BigDecimal usrId, String currentPlainPassword, String newPlainPassword) throws SQLException {
        if (usrId == null || currentPlainPassword == null || newPlainPassword == null) {
            return false;
        }
        String trimmedCurrent = currentPlainPassword.trim();
        String trimmedNew = newPlainPassword.trim();

        if (trimmedNew.length() < 8) {
            throw new SQLException("New password must be at least 8 characters long.");
        }

        String selectSql = "SELECT password FROM public.usr WHERE usr_id = ? AND status = 'ACTIVE'";
        String updateSql = "UPDATE public.usr SET password = ? WHERE usr_id = ?";

        try (Connection conn = getConnection()) {
            String storedHash = null;
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setBigDecimal(1, usrId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        storedHash = rs.getString("password");
                    }
                }
            }

            if (storedHash == null || !BCrypt.checkpw(trimmedCurrent, storedHash)) {
                return false;
            }

            String newHash = BCrypt.hashpw(trimmedNew, BCrypt.gensalt());
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setString(1, newHash);
                updatePs.setBigDecimal(2, usrId);
                return updatePs.executeUpdate() == 1;
            }
        }
    }

    public void updateTableColumnWidths(BigDecimal usrId, String tableColumnWidths) throws SQLException {
        if (usrId == null) {
            return;
        }
        String sql = "UPDATE public.usr SET table_column_widths = ? WHERE usr_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableColumnWidths);
            ps.setBigDecimal(2, usrId);
            ps.executeUpdate();
        }
    }
}
