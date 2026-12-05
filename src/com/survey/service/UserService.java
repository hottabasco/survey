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

@ApplicationScoped
public class UserService extends BaseDatabaseService {
	private static final long serialVersionUID = 1L;
	private static final Logger logger = Logger.getLogger(UserService.class.getName());

	public User authenticate(String accountName, String plainPassword) {
		if(accountName == null || plainPassword == null) {
			return null;
		}
		String sql = "SELECT u.usr_id, u.account_name, u.first_name, u.last_name, u.role, u.password, " +
			"u.organisation_id, o.organisation_name " +
			"FROM public.usr u " +
			"LEFT JOIN public.organisation o ON u.organisation_id = o.organisation_id " +
			"WHERE u.account_name = ? " +
			"AND u.start_date <= CURRENT_DATE " +
			"AND (u.end_date IS NULL OR u.end_date >= CURRENT_DATE)";
		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, accountName.trim());
			try (ResultSet rs = ps.executeQuery()) {
				if(rs.next()) {
					String storedHash = rs.getString("password");
					if(storedHash != null && BCrypt.checkpw(plainPassword, storedHash)) {
						User user = new User();
						user.setUsrId(rs.getBigDecimal("usr_id"));
						user.setAccountName(rs.getString("account_name"));
						user.setFirstName(rs.getString("first_name"));
						user.setLastName(rs.getString("last_name"));
						user.setRole(rs.getString("role"));
						int orgId = rs.getInt("organisation_id");
						user.setOrganisationId(rs.wasNull() ? null : orgId);
						user.setOrganisationName(rs.getString("organisation_name"));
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
			"u.start_date, u.end_date, u.organisation_id, o.organisation_name " +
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
				list.add(u);
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching users", e);
		}
		return list;
	}

	public void saveUser(User u) throws SQLException {
		boolean hasNewPassword = (u.getPlainPassword() != null && !u.getPlainPassword().trim().isEmpty());

		if(hasNewPassword) {
			String hashed = BCrypt.hashpw(u.getPlainPassword().trim(), BCrypt.gensalt());
			String sql = "INSERT INTO public.usr (usr_id, account_name, first_name, last_name, role, password, start_date, end_date, organisation_id) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
				"ON CONFLICT (usr_id) DO UPDATE SET " +
				"account_name = ?, first_name = ?, last_name = ?, role = ?, password = ?, start_date = ?, end_date = ?, organisation_id = ?";

			try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setBigDecimal(1, u.getUsrId());
				ps.setString(2, u.getAccountName().trim());
				ps.setString(3, u.getFirstName().trim());
				ps.setString(4, u.getLastName().trim());
				ps.setString(5, u.getRole());
				ps.setString(6, hashed);
				ps.setDate(7, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
				if(u.getEndDate() != null) ps.setDate(8, Date.valueOf(u.getEndDate()));
				else ps.setNull(8, Types.DATE);
				if(u.getOrganisationId() != null) ps.setInt(9, u.getOrganisationId());
				else ps.setNull(9, Types.INTEGER);

				ps.setString(10, u.getAccountName().trim());
				ps.setString(11, u.getFirstName().trim());
				ps.setString(12, u.getLastName().trim());
				ps.setString(13, u.getRole());
				ps.setString(14, hashed);
				ps.setDate(15, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
				if(u.getEndDate() != null) ps.setDate(16, Date.valueOf(u.getEndDate()));
				else ps.setNull(16, Types.DATE);
				if(u.getOrganisationId() != null) ps.setInt(17, u.getOrganisationId());
				else ps.setNull(17, Types.INTEGER);

				ps.executeUpdate();
			}
		} else {
			String sql = "UPDATE public.usr SET account_name = ?, first_name = ?, last_name = ?, role = ?, start_date = ?, end_date = ?, organisation_id = ? " +
				"WHERE usr_id = ?";
			try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setString(1, u.getAccountName().trim());
				ps.setString(2, u.getFirstName().trim());
				ps.setString(3, u.getLastName().trim());
				ps.setString(4, u.getRole());
				ps.setDate(5, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
				if(u.getEndDate() != null) ps.setDate(6, Date.valueOf(u.getEndDate()));
				else ps.setNull(6, Types.DATE);
				if(u.getOrganisationId() != null) ps.setInt(7, u.getOrganisationId());
				else ps.setNull(7, Types.INTEGER);
				ps.setBigDecimal(8, u.getUsrId());

				int updated = ps.executeUpdate();
				if(updated == 0) {
					throw new SQLException("Password is required when creating a new user.");
				}
			}
		}
	}

	public int importUsers(List<User> users) throws SQLException {
		String sql = "INSERT INTO public.usr " +
			"(account_name, first_name, last_name, role, password, start_date, end_date, organisation_id) " +
			"VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

		Connection conn = null;
		try {
			conn = getConnection();
			conn.setAutoCommit(false);

			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				for (User u : users) {
					ps.setString(1, trimOrNull(u.getAccountName()));
					ps.setString(2, u.getFirstName().trim());
					ps.setString(3, u.getLastName().trim());
					ps.setString(4, u.getRole().trim());

					String rawPwd = u.getPlainPassword().trim();
					String hashedPwd = (rawPwd.startsWith("$2a$") || rawPwd.startsWith("$2b$") || rawPwd.startsWith("$2y$"))
						? rawPwd
						: BCrypt.hashpw(rawPwd, BCrypt.gensalt());
					ps.setString(5, hashedPwd);

					if (u.getStartDate() != null) {
						ps.setDate(6, Date.valueOf(u.getStartDate()));
					} else {
						ps.setDate(6, Date.valueOf(LocalDate.now()));
					}

					if (u.getEndDate() != null) {
						ps.setDate(7, Date.valueOf(u.getEndDate()));
					} else {
						ps.setNull(7, Types.DATE);
					}

					ps.setInt(8, u.getOrganisationId());
					ps.addBatch();
				}
				ps.executeBatch();
			}

			conn.commit();
			return users.size();
		} catch (SQLException e) {
			if (conn != null) {
				try {
					conn.rollback();
				} catch (SQLException ex) {
					logger.log(Level.SEVERE, "Rollback failed during user CSV import", ex);
				}
			}
			throw e;
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException ex) {
					logger.log(Level.WARNING, "Failed to reset/close connection", ex);
				}
			}
		}
	}
}
