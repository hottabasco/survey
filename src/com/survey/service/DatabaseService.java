package com.survey.service;

import com.survey.model.SurveyReport;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.survey.model.User;
import org.mindrot.jbcrypt.BCrypt; // From jbcrypt-0.4.j
import java.time.LocalDate;
import com.survey.model.DataSet;
import com.survey.model.Contractor;
import com.survey.model.Quote;
import com.survey.model.Organisation;

@ApplicationScoped
public class DatabaseService implements Serializable {
	private static final long serialVersionUID = 1L;
	private String dbUrl;
	private String dbUser;
	private String dbPassword;

	// Automatically inherits settings from the "com.survey" parent logger
	private static final Logger logger = Logger.getLogger(DatabaseService.class.getName());

	static {
		try {
			Class.forName("org.postgresql.Driver");
			logger.log(Level.INFO, "JDBC driver loaded");
		} catch (ClassNotFoundException e) {
			logger.log(Level.SEVERE, "Error loading JDBC driver", e);
		}
	}

	@PostConstruct
	public void init() {
		Properties props = new Properties();
		try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream("survey.properties")) {
			if(input == null) {
				logger.log(Level.SEVERE, "Unable to find survey.properties on the classpath");
				throw new IllegalStateException("Missing survey.properties on classpath");
			}
			props.load(input);
			this.dbUrl = props.getProperty("db.url");
			this.dbUser = props.getProperty("db.user");
			this.dbPassword = props.getProperty("db.password");
			logger.log(Level.INFO, "Database configuration loaded from survey.properties");
		} catch (IOException e) {
			logger.log(Level.SEVERE, "Error reading survey.properties", e);
			throw new IllegalStateException("Failed to load survey.properties", e);
		}
	}

	private Connection getConnection() throws SQLException {
		return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
	}

	public List < SurveyReport > findAll() {
		return findByTranche(null);
	}

	public List < SurveyReport > findByTranche(String tranche) {
		List < SurveyReport > list = new ArrayList < > ();
		boolean hasFilter = (tranche != null && !tranche.trim().isEmpty());
		String sql = "SELECT item_id, \"Type\", \"Element Type\", \"Location\", \"Description\", \"Maintenance Required\", \"Priority\", \"Tranche\", \"Notes\" " + "FROM public.survey_report " + (hasFilter ? "WHERE \"Tranche\" = ? " : "") + "ORDER BY item_id ASC";
		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			if(hasFilter) {
				ps.setString(1, tranche.trim());
			}
			try (ResultSet rs = ps.executeQuery()) {
				while(rs.next()) {
					SurveyReport r = new SurveyReport();
					r.setItemId(rs.getBigDecimal("item_id"));
					r.setType(rs.getString(2));
					r.setElementType(rs.getString(3));
					r.setLocation(rs.getString(4));
					r.setDescription(rs.getString(5));
					r.setMaintenanceRequired(rs.getString(6));
					r.setPriority(rs.getObject(7) != null ? rs.getBoolean(7) : null);
					r.setTranche(rs.getString(8));
					r.setNotes(rs.getString(9));
					list.add(r);
				}
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "JDBC Error", e);
		}
		return list;
	}

	public List<DataSet> findActiveDataSets() {
		List<DataSet> list = new ArrayList<>();
		String sql = "SELECT ds.data_set_id, ds.data_set_name, ds.data_set_description, " +
					 "ds.start_date, ds.end_date, ds.organisation_id, o.organisation_name " +
					 "FROM public.survey_data_set ds " +
					 "LEFT JOIN public.organisation o ON ds.organisation_id = o.organisation_id " +
					 "WHERE ds.start_date <= CURRENT_DATE " +
					 "AND (ds.end_date IS NULL OR ds.end_date >= CURRENT_DATE) " +
					 "ORDER BY ds.data_set_id DESC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapDataSet(rs));
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "JDBC Error fetching active data sets", e);
		}
		return list;
	}

	public List<SurveyReport> findFiltered(Integer dataSetId, String tranche) {
		return findFiltered(dataSetId, tranche, null, false);
	}

	public List<SurveyReport> findFiltered(Integer dataSetId, String tranche, String searchQuery, boolean highPriorityOnly) {
		List<SurveyReport> list = new ArrayList<>();
		boolean hasDataSet = (dataSetId != null);
		boolean hasTranche = (tranche != null && !tranche.trim().isEmpty());
		boolean hasSearch = (searchQuery != null && !searchQuery.trim().isEmpty());

		StringBuilder sql = new StringBuilder(
			"SELECT sr.item_id, sr.\"Type\", sr.\"Element Type\", sr.\"Location\", sr.\"Description\", " +
			"sr.\"Maintenance Required\", sr.\"Priority\", sr.\"Tranche\", sr.\"Notes\", sr.data_set_id, " +
			"ds.data_set_name, ds.data_set_description " +
			"FROM public.survey_report sr " +
			"LEFT JOIN public.survey_data_set ds ON sr.data_set_id = ds.data_set_id " +
			"WHERE 1=1 "
		);

		if (hasDataSet) {
			sql.append("AND sr.data_set_id = ? ");
		}
		if (hasTranche) {
			sql.append("AND sr.\"Tranche\" ILIKE ? ");
		}
		if (highPriorityOnly) {
			sql.append("AND sr.\"Priority\" = TRUE ");
		}
		if (hasSearch) {
			sql.append("AND (")
			   .append("CAST(sr.item_id AS TEXT) ILIKE ? OR ")
			   .append("COALESCE(sr.\"Type\", '') ILIKE ? OR ")
			   .append("COALESCE(sr.\"Element Type\", '') ILIKE ? OR ")
			   .append("COALESCE(sr.\"Location\", '') ILIKE ? OR ")
			   .append("COALESCE(sr.\"Description\", '') ILIKE ? OR ")
			   .append("COALESCE(sr.\"Maintenance Required\", '') ILIKE ? OR ")
			   .append("COALESCE(sr.\"Tranche\", '') ILIKE ? OR ")
			   .append("COALESCE(sr.\"Notes\", '') ILIKE ?")
			   .append(") ");
		}

		sql.append("ORDER BY sr.data_set_id DESC, sr.item_id ASC");

		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql.toString())) {

			int paramIdx = 1;
			if (hasDataSet) {
				ps.setInt(paramIdx++, dataSetId);
			}
			if (hasTranche) {
				ps.setString(paramIdx++, "%" + tranche.trim() + "%");
			}
			if (hasSearch) {
				String pattern = "%" + searchQuery.trim() + "%";
				for (int i = 0; i < 8; i++) {
					ps.setString(paramIdx++, pattern);
				}
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					SurveyReport r = new SurveyReport();
					r.setItemId(rs.getBigDecimal(1));
					r.setType(rs.getString(2));
					r.setElementType(rs.getString(3));
					r.setLocation(rs.getString(4));
					r.setDescription(rs.getString(5));
					r.setMaintenanceRequired(rs.getString(6));
					r.setPriority(rs.getObject(7) != null ? rs.getBoolean(7) : null);
					r.setTranche(rs.getString(8));
					r.setNotes(rs.getString(9));
					r.setDataSetId(rs.getInt(10));
					r.setDataSetName(rs.getString(11));
					r.setDataSetDescription(rs.getString(12));
					list.add(r);
				}
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "JDBC Error fetching filtered survey reports", e);
		}
		return list;
	}

	public List<DataSet> findAllDataSets() {
		List<DataSet> list = new ArrayList<>();
		String sql = "SELECT ds.data_set_id, ds.data_set_name, ds.data_set_description, " +
					 "ds.start_date, ds.end_date, ds.organisation_id, o.organisation_name " +
					 "FROM public.survey_data_set ds " +
					 "LEFT JOIN public.organisation o ON ds.organisation_id = o.organisation_id " +
					 "ORDER BY ds.data_set_id DESC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapDataSet(rs));
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching all data sets", e);
		}
		return list;
	}

	private DataSet mapDataSet(ResultSet rs) throws SQLException {
		DataSet ds = new DataSet();
		ds.setDataSetId(rs.getInt("data_set_id"));
		ds.setDataSetName(rs.getString("data_set_name"));
		ds.setDataSetDescription(rs.getString("data_set_description"));
		Date sd = rs.getDate("start_date");
		ds.setStartDate(sd != null ? sd.toLocalDate() : null);
		Date ed = rs.getDate("end_date");
		ds.setEndDate(ed != null ? ed.toLocalDate() : null);
		int orgId = rs.getInt("organisation_id");
		ds.setOrganisationId(rs.wasNull() ? null : orgId);
		ds.setOrganisationName(rs.getString("organisation_name"));
		return ds;
	}

	public void saveDataSet(DataSet ds) throws SQLException {
		if (ds.getDataSetId() == null) {
			String sql = "INSERT INTO public.survey_data_set (data_set_name, data_set_description, start_date, end_date, organisation_id) " +
						 "VALUES (?, ?, ?, ?, ?)";
			try (Connection conn = getConnection();
				 PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setString(1, ds.getDataSetName().trim());
				ps.setString(2, ds.getDataSetDescription().trim());
				ps.setDate(3, ds.getStartDate() != null ? Date.valueOf(ds.getStartDate()) : Date.valueOf(LocalDate.now()));
				if (ds.getEndDate() != null) ps.setDate(4, Date.valueOf(ds.getEndDate()));
				else ps.setNull(4, Types.DATE);
				if (ds.getOrganisationId() != null) ps.setInt(5, ds.getOrganisationId());
				else ps.setNull(5, Types.INTEGER);
				ps.executeUpdate();
			}
		} else {
			String sql = "UPDATE public.survey_data_set " +
						 "SET data_set_name = ?, data_set_description = ?, start_date = ?, end_date = ?, organisation_id = ? " +
						 "WHERE data_set_id = ?";
			try (Connection conn = getConnection();
				 PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setString(1, ds.getDataSetName().trim());
				ps.setString(2, ds.getDataSetDescription().trim());
				ps.setDate(3, ds.getStartDate() != null ? Date.valueOf(ds.getStartDate()) : Date.valueOf(LocalDate.now()));
				if (ds.getEndDate() != null) ps.setDate(4, Date.valueOf(ds.getEndDate()));
				else ps.setNull(4, Types.DATE);
				if (ds.getOrganisationId() != null) ps.setInt(5, ds.getOrganisationId());
				else ps.setNull(5, Types.INTEGER);
				ps.setInt(6, ds.getDataSetId());
				ps.executeUpdate();
			}
		}
	}

        public void save(SurveyReport r) {
            String sql = "INSERT INTO public.survey_report " +
                         "(data_set_id, item_id, \"Type\", \"Element Type\", \"Location\", \"Description\", \"Maintenance Required\", \"Priority\", \"Tranche\", \"Notes\") " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                         "ON CONFLICT (data_set_id, item_id) DO UPDATE SET " +
                         "\"Type\" = ?, \"Element Type\" = ?, \"Location\" = ?, \"Description\" = ?, \"Maintenance Required\" = ?, \"Priority\" = ?, \"Tranche\" = ?, \"Notes\" = ?";
        
            int dsId = (r.getDataSetId() != null) ? r.getDataSetId() : 1;
        
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
        
                // INSERT values
                ps.setInt(1, dsId);
                ps.setBigDecimal(2, r.getItemId());
                ps.setString(3, r.getType());
                ps.setString(4, r.getElementType());
                ps.setString(5, r.getLocation());
                ps.setString(6, r.getDescription());
                ps.setString(7, r.getMaintenanceRequired());
                if (r.getPriority() != null) ps.setBoolean(8, r.getPriority()); else ps.setNull(8, Types.BOOLEAN);
                ps.setString(9, r.getTranche());
                ps.setString(10, r.getNotes());
        
                // ON CONFLICT DO UPDATE values
                ps.setString(11, r.getType());
                ps.setString(12, r.getElementType());
                ps.setString(13, r.getLocation());
                ps.setString(14, r.getDescription());
                ps.setString(15, r.getMaintenanceRequired());
                if (r.getPriority() != null) ps.setBoolean(16, r.getPriority()); else ps.setNull(16, Types.BOOLEAN);
                ps.setString(17, r.getTranche());
                ps.setString(18, r.getNotes());
        
                ps.executeUpdate();
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "JDBC Error", e);
            }
        }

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
					// Verify the password against the BCrypt hash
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

	public List<User> findAllUsers() {
		List<User> list = new ArrayList<>();
		String sql = "SELECT u.usr_id, u.account_name, u.first_name, u.last_name, u.role, " +
					 "u.start_date, u.end_date, u.organisation_id, o.organisation_name " +
					 "FROM public.usr u " +
					 "LEFT JOIN public.organisation o ON u.organisation_id = o.organisation_id " +
					 "ORDER BY u.usr_id ASC";

		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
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

		if (hasNewPassword) {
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
				if (u.getEndDate() != null) ps.setDate(8, Date.valueOf(u.getEndDate()));
				else ps.setNull(8, Types.DATE);
				if (u.getOrganisationId() != null) ps.setInt(9, u.getOrganisationId());
				else ps.setNull(9, Types.INTEGER);

				ps.setString(10, u.getAccountName().trim());
				ps.setString(11, u.getFirstName().trim());
				ps.setString(12, u.getLastName().trim());
				ps.setString(13, u.getRole());
				ps.setString(14, hashed);
				ps.setDate(15, u.getStartDate() != null ? Date.valueOf(u.getStartDate()) : Date.valueOf(LocalDate.now()));
				if (u.getEndDate() != null) ps.setDate(16, Date.valueOf(u.getEndDate()));
				else ps.setNull(16, Types.DATE);
				if (u.getOrganisationId() != null) ps.setInt(17, u.getOrganisationId());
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
				if (u.getEndDate() != null) ps.setDate(6, Date.valueOf(u.getEndDate()));
				else ps.setNull(6, Types.DATE);
				if (u.getOrganisationId() != null) ps.setInt(7, u.getOrganisationId());
				else ps.setNull(7, Types.INTEGER);
				ps.setBigDecimal(8, u.getUsrId());

				int updated = ps.executeUpdate();
				if (updated == 0) {
					throw new SQLException("Password is required when creating a new user.");
				}
			}
		}
	}

	public int importSurveyDataSet(String dataSetName, String dataSetDescription, Integer organisationId, List<SurveyReport> records) throws SQLException {
		String insertDataSetSql = "INSERT INTO public.survey_data_set (data_set_name, data_set_description, organisation_id) VALUES (?, ?, ?)";
                String insertReportSql = "INSERT INTO public.survey_report " +
                        "(item_id, \"Type\", \"Element Type\", \"Location\", \"Description\", \"Maintenance Required\", \"Priority\", \"Tranche\", \"Notes\", data_set_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		Connection conn = null;
		try {
			conn = getConnection();
			conn.setAutoCommit(false);

			int generatedDataSetId;
			try (PreparedStatement psDs = conn.prepareStatement(insertDataSetSql, Statement.RETURN_GENERATED_KEYS)) {
				psDs.setString(1, dataSetName.trim());
				psDs.setString(2, dataSetDescription.trim());
				if (organisationId != null) {
					psDs.setInt(3, organisationId);
				} else {
					psDs.setNull(3, Types.INTEGER);
				}
				psDs.executeUpdate();

				try (ResultSet keys = psDs.getGeneratedKeys()) {
					if(keys.next()) {
						generatedDataSetId = keys.getInt(1);
					} else {
						throw new SQLException("Failed to retrieve generated data_set_id.");
					}
				}
			}

			try (PreparedStatement psRep = conn.prepareStatement(insertReportSql)) {
				for(SurveyReport r: records) {
					psRep.setBigDecimal(1, r.getItemId());
					psRep.setString(2, r.getType());
					psRep.setString(3, r.getElementType());
					psRep.setString(4, r.getLocation());
					psRep.setString(5, r.getDescription());
					psRep.setString(6, r.getMaintenanceRequired());
					if(r.getPriority() != null) {
						psRep.setBoolean(7, r.getPriority());
					} else {
						psRep.setNull(7, Types.BOOLEAN);
					}
					psRep.setString(8, r.getTranche());
					psRep.setString(9, r.getNotes());
					psRep.setInt(10, generatedDataSetId);
					psRep.addBatch();
				}
				psRep.executeBatch();
			}

			conn.commit();
			return generatedDataSetId;

		} catch (SQLException e) {
			if(conn != null) {
				try {
					conn.rollback();
				} catch (SQLException rollbackEx) {
					logger.log(Level.SEVERE, "Rollback failed", rollbackEx);
				}
			}
			throw e;
		} finally {
			if(conn != null) {
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException closeEx) {
					logger.log(Level.WARNING, "Failed to close connection", closeEx);
				}
			}
		}
	}

	public List<Contractor> findAllContractors() {
		List<Contractor> list = new ArrayList<>();
		String sql = "SELECT contractor_id, business_name, contact_name, trade, email_address, " +
					 "phone, address, notes, start_date, end_date " +
					 "FROM public.contractor ORDER BY business_name ASC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapContractor(rs));
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching all contractors", e);
		}
		return list;
	}

	public List<Contractor> findActiveContractors() {
		List<Contractor> list = new ArrayList<>();
		String sql = "SELECT contractor_id, business_name, contact_name, trade, email_address, " +
					 "phone, address, notes, start_date, end_date " +
					 "FROM public.contractor " +
					 "WHERE start_date <= CURRENT_DATE " +
					 "AND (end_date IS NULL OR end_date >= CURRENT_DATE) " +
					 "ORDER BY business_name ASC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapContractor(rs));
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching active contractors", e);
		}
		return list;
	}

	private Contractor mapContractor(ResultSet rs) throws SQLException {
		Contractor c = new Contractor();
		c.setContractorId(rs.getInt("contractor_id"));
		c.setBusinessName(rs.getString("business_name"));
		c.setContactName(rs.getString("contact_name"));
		c.setTrade(rs.getString("trade"));
		c.setEmailAddress(rs.getString("email_address"));
		c.setPhone(rs.getString("phone"));
		c.setAddress(rs.getString("address"));
		c.setNotes(rs.getString("notes"));
		Date sd = rs.getDate("start_date");
		c.setStartDate(sd != null ? sd.toLocalDate() : null);
		Date ed = rs.getDate("end_date");
		c.setEndDate(ed != null ? ed.toLocalDate() : null);
		return c;
	}

	public void saveContractor(Contractor c) throws SQLException {
		if (c.getContractorId() == null) {
			String sql = "INSERT INTO public.contractor " +
						 "(business_name, contact_name, trade, email_address, phone, address, notes, start_date, end_date) " +
						 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
			try (Connection conn = getConnection();
				 PreparedStatement ps = conn.prepareStatement(sql)) {
				setContractorParams(ps, c);
				ps.executeUpdate();
			}
		} else {
			String sql = "UPDATE public.contractor SET " +
						 "business_name = ?, contact_name = ?, trade = ?, email_address = ?, " +
						 "phone = ?, address = ?, notes = ?, start_date = ?, end_date = ? " +
						 "WHERE contractor_id = ?";
			try (Connection conn = getConnection();
				 PreparedStatement ps = conn.prepareStatement(sql)) {
				setContractorParams(ps, c);
				ps.setInt(10, c.getContractorId());
				ps.executeUpdate();
			}
		}
	}

	private void setContractorParams(PreparedStatement ps, Contractor c) throws SQLException {
		ps.setString(1, c.getBusinessName().trim());
		ps.setString(2, trimOrNull(c.getContactName()));
		ps.setString(3, trimOrNull(c.getTrade()));
		ps.setString(4, trimOrNull(c.getEmailAddress()));
		ps.setString(5, trimOrNull(c.getPhone()));
		ps.setString(6, trimOrNull(c.getAddress()));
		ps.setString(7, trimOrNull(c.getNotes()));
		ps.setDate(8, c.getStartDate() != null ? Date.valueOf(c.getStartDate()) : Date.valueOf(LocalDate.now()));
		if (c.getEndDate() != null) {
			ps.setDate(9, Date.valueOf(c.getEndDate()));
		} else {
			ps.setNull(9, Types.DATE);
		}
	}

	public void deleteContractor(Integer contractorId) throws SQLException {
		String sql = "DELETE FROM public.contractor WHERE contractor_id = ?";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, contractorId);
			ps.executeUpdate();
		}
	}

	private String trimOrNull(String s) {
		return (s == null || s.trim().isEmpty()) ? null : s.trim();
	}

	public List<Quote> findAllQuotes() {
		List<Quote> list = new ArrayList<>();
                String sql = "SELECT quote_id, contractor_id, contractor_name, quote_title, qoute_date, " +
                             "quote_option, quote_body, data_set_id, data_set_name, tranche, quote_active, quote_accepted, price " +
                             "FROM public.quote ORDER BY qoute_date DESC, quote_id DESC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Quote q = new Quote();
				q.setQuoteId(rs.getInt("quote_id"));
				q.setContractorId(rs.getInt("contractor_id"));
				q.setContractorName(rs.getString("contractor_name"));
				q.setQuoteTitle(rs.getString("quote_title"));
				Date qd = rs.getDate("qoute_date");
				q.setQuoteDate(qd != null ? qd.toLocalDate() : null);
				q.setQuoteOption(rs.getString("quote_option"));
				q.setQuoteBody(rs.getString("quote_body"));
				int dsId = rs.getInt("data_set_id");
				q.setDataSetId(rs.wasNull() ? null : dsId);
				q.setDataSetName(rs.getString("data_set_name"));
				q.setTranche(rs.getString("tranche"));
				q.setQuoteActive(rs.getObject("quote_active") != null ? rs.getBoolean("quote_active") : Boolean.TRUE);
				q.setQuoteAccepted(rs.getObject("quote_accepted") != null ? rs.getBoolean("quote_accepted") : Boolean.FALSE);
                                q.setPrice(rs.getBigDecimal("price"));
				list.add(q);
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching quotes", e);
		}
		return list;
	}

	public void saveQuote(Quote q) throws SQLException {
		try (Connection conn = getConnection()) {
			String resolvedContractorName = resolveContractorName(conn, q.getContractorId());
			if (resolvedContractorName == null) {
				throw new SQLException("Selected contractor could not be found.");
			}
			String resolvedDataSetName = (q.getDataSetId() != null)
				? resolveDataSetName(conn, q.getDataSetId())
				: null;

			if (q.getQuoteId() == null) {
                                String sql = "INSERT INTO public.quote " +
                                             "(contractor_id, contractor_name, quote_title, qoute_date, quote_option, " +
                                             "quote_body, data_set_id, data_set_name, tranche, quote_active, quote_accepted, price) " +
                                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
				try (PreparedStatement ps = conn.prepareStatement(sql)) {
					setQuoteParams(ps, q, resolvedContractorName, resolvedDataSetName);
					ps.executeUpdate();
				}
			} else {
                                String sql = "UPDATE public.quote SET " +
                                             "contractor_id = ?, contractor_name = ?, quote_title = ?, qoute_date = ?, " +
                                             "quote_option = ?, quote_body = ?, data_set_id = ?, data_set_name = ?, " +
                                             "tranche = ?, quote_active = ?, quote_accepted = ?, price = ? " +
                                             "WHERE quote_id = ?";
				try (PreparedStatement ps = conn.prepareStatement(sql)) {
					setQuoteParams(ps, q, resolvedContractorName, resolvedDataSetName);
					ps.setInt(13, q.getQuoteId());
					ps.executeUpdate();
				}
			}
		}
	}

	private void setQuoteParams(PreparedStatement ps, Quote q, String contractorName, String dataSetName) throws SQLException {
		ps.setInt(1, q.getContractorId());
		ps.setString(2, contractorName);
		ps.setString(3, trimOrNull(q.getQuoteTitle()));
		ps.setDate(4, q.getQuoteDate() != null ? Date.valueOf(q.getQuoteDate()) : Date.valueOf(LocalDate.now()));
		ps.setString(5, trimOrNull(q.getQuoteOption()));
		ps.setString(6, trimOrNull(q.getQuoteBody()));
		if (q.getDataSetId() != null) {
			ps.setInt(7, q.getDataSetId());
		} else {
			ps.setNull(7, Types.INTEGER);
		}
		ps.setString(8, dataSetName);
		ps.setString(9, trimOrNull(q.getTranche()));
		ps.setBoolean(10, q.getQuoteActive() != null ? q.getQuoteActive() : true);
		ps.setBoolean(11, q.getQuoteAccepted() != null ? q.getQuoteAccepted() : false);
                if (q.getPrice() != null) {
                    ps.setBigDecimal(12, q.getPrice());
                } else {
                    ps.setNull(12, Types.NUMERIC);
                }
	}

	private String resolveContractorName(Connection conn, Integer contractorId) throws SQLException {
		if (contractorId == null) return null;
		String sql = "SELECT business_name FROM public.contractor WHERE contractor_id = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, contractorId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getString("business_name") : null;
			}
		}
	}

	private String resolveDataSetName(Connection conn, Integer dataSetId) throws SQLException {
		if (dataSetId == null) return null;
		String sql = "SELECT data_set_name FROM public.survey_data_set WHERE data_set_id = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, dataSetId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getString("data_set_name") : null;
			}
		}
	}

	public void deleteQuote(Integer quoteId) throws SQLException {
		String sql = "DELETE FROM public.quote WHERE quote_id = ?";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, quoteId);
			ps.executeUpdate();
		}
	}

	public List<Organisation> findAllOrganisations() {
		List<Organisation> list = new ArrayList<>();
		String sql = "SELECT organisation_id, organisation_name, organisation_code, address, start_date, organisation_active " +
					 "FROM public.organisation ORDER BY organisation_name ASC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapOrganisation(rs));
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching all organisations", e);
		}
		return list;
	}

	public List<Organisation> findActiveOrganisations() {
		List<Organisation> list = new ArrayList<>();
		String sql = "SELECT organisation_id, organisation_name, organisation_code, address, start_date, organisation_active " +
					 "FROM public.organisation " +
					 "WHERE organisation_active = TRUE " +
					 "ORDER BY organisation_name ASC";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapOrganisation(rs));
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "Error fetching active organisations", e);
		}
		return list;
	}

	private Organisation mapOrganisation(ResultSet rs) throws SQLException {
		Organisation o = new Organisation();
		o.setOrganisationId(rs.getInt("organisation_id"));
		o.setOrganisationName(rs.getString("organisation_name"));
		o.setOrganisationCode(rs.getString("organisation_code"));
		o.setAddress(rs.getString("address"));
		Date sd = rs.getDate("start_date");
		o.setStartDate(sd != null ? sd.toLocalDate() : null);
		o.setOrganisationActive(rs.getObject("organisation_active") != null ? rs.getBoolean("organisation_active") : Boolean.TRUE);
		return o;
	}

	public void saveOrganisation(Organisation o) throws SQLException {
		if (o.getOrganisationId() == null) {
			String sql = "INSERT INTO public.organisation " +
						 "(organisation_name, organisation_code, address, start_date, organisation_active) " +
						 "VALUES (?, ?, ?, ?, ?)";
			try (Connection conn = getConnection();
				 PreparedStatement ps = conn.prepareStatement(sql)) {
				setOrganisationParams(ps, o);
				ps.executeUpdate();
			}
		} else {
			String sql = "UPDATE public.organisation SET " +
						 "organisation_name = ?, organisation_code = ?, address = ?, start_date = ?, organisation_active = ? " +
						 "WHERE organisation_id = ?";
			try (Connection conn = getConnection();
				 PreparedStatement ps = conn.prepareStatement(sql)) {
				setOrganisationParams(ps, o);
				ps.setInt(6, o.getOrganisationId());
				ps.executeUpdate();
			}
		}
	}

	private void setOrganisationParams(PreparedStatement ps, Organisation o) throws SQLException {
		ps.setString(1, o.getOrganisationName().trim());
		ps.setString(2, trimOrNull(o.getOrganisationCode()));
		ps.setString(3, trimOrNull(o.getAddress()));
		ps.setDate(4, o.getStartDate() != null ? Date.valueOf(o.getStartDate()) : Date.valueOf(LocalDate.now()));
		ps.setBoolean(5, o.getOrganisationActive() != null ? o.getOrganisationActive() : true);
	}

	public void deleteOrganisation(Integer organisationId) throws SQLException {
		String sql = "DELETE FROM public.organisation WHERE organisation_id = ?";
		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, organisationId);
			ps.executeUpdate();
		}
	}
}
