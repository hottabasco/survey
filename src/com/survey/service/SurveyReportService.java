package com.survey.service;

import com.survey.model.SurveyReport;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class SurveyReportService extends BaseDatabaseService {
	private static final long serialVersionUID = 1L;
	private static final Logger logger = Logger.getLogger(SurveyReportService.class.getName());

	public List < SurveyReport > findFiltered(Integer dataSetId, String tranche, String searchQuery, boolean highPriorityOnly) {
		return findFiltered(dataSetId, tranche, searchQuery, highPriorityOnly, null);
	}

	public List < SurveyReport > findFiltered(Integer dataSetId, String tranche, String searchQuery, boolean highPriorityOnly, Integer organisationId) {
		List < SurveyReport > list = new ArrayList < > ();
		boolean hasDataSet = (dataSetId != null);
		boolean hasTranche = (tranche != null && !tranche.trim().isEmpty());
		boolean hasSearch = (searchQuery != null && !searchQuery.trim().isEmpty());
		boolean hasOrg = (organisationId != null);

		StringBuilder sql = new StringBuilder(
			"SELECT sr.item_id, sr.survey_ref, sr.\"Type\", sr.\"Element Type\", sr.\"Location\", sr.\"Description\", " +
			"sr.\"Maintenance Required\", sr.\"Priority\", sr.\"Tranche\", sr.\"Notes\", sr.data_set_id, " +
			"ds.data_set_name, ds.data_set_description, sr.organisation_id, o.organisation_name " +
			"FROM public.survey_report sr " +
			"LEFT JOIN public.survey_data_set ds ON sr.data_set_id = ds.data_set_id " +
			"LEFT JOIN public.organisation o ON sr.organisation_id = o.organisation_id " +
			"WHERE 1=1 "
		);

		if(hasOrg) {
			sql.append("AND sr.organisation_id = ? ");
		}
		if(hasDataSet) {
			sql.append("AND sr.data_set_id = ? ");
		}
		if(hasTranche) {
			sql.append("AND sr.\"Tranche\" ILIKE ? ");
		}
		if(highPriorityOnly) {
			sql.append("AND sr.\"Priority\" = TRUE ");
		}
		if(hasSearch) {
			sql.append("AND (")
				.append("CAST(sr.survey_ref AS TEXT) ILIKE ? OR ")
				.append("COALESCE(sr.\"Type\", '') ILIKE ? OR ")
				.append("COALESCE(sr.\"Element Type\", '') ILIKE ? OR ")
				.append("COALESCE(sr.\"Location\", '') ILIKE ? OR ")
				.append("COALESCE(sr.\"Description\", '') ILIKE ? OR ")
				.append("COALESCE(sr.\"Maintenance Required\", '') ILIKE ? OR ")
				.append("COALESCE(sr.\"Tranche\", '') ILIKE ? OR ")
				.append("COALESCE(sr.\"Notes\", '') ILIKE ?")
				.append(") ");
		}

		sql.append("ORDER BY sr.data_set_id DESC, sr.survey_ref ASC");

		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

			int paramIdx = 1;
			if(hasOrg) {
				ps.setInt(paramIdx++, organisationId);
			}
			if(hasDataSet) {
				ps.setInt(paramIdx++, dataSetId);
			}
			if(hasTranche) {
				ps.setString(paramIdx++, "%" + tranche.trim() + "%");
			}
			if(hasSearch) {
				String pattern = "%" + searchQuery.trim() + "%";
				for(int i = 0; i < 8; i++) {
					ps.setString(paramIdx++, pattern);
				}
			}

			try (ResultSet rs = ps.executeQuery()) {
				while(rs.next()) {
					SurveyReport r = new SurveyReport();
					r.setItemId(rs.getInt(1));
					r.setSurveyRef(rs.getString(2));
					r.setType(rs.getString(3));
					r.setElementType(rs.getString(4));
					r.setLocation(rs.getString(5));
					r.setDescription(rs.getString(6));
					r.setMaintenanceRequired(rs.getString(7));
					r.setPriority(rs.getObject(8) != null ? rs.getBoolean(8) : null);
					r.setTranche(rs.getString(9));
					r.setNotes(rs.getString(10));
					r.setDataSetId(rs.getInt(11));
					r.setDataSetName(rs.getString(12));
					r.setDataSetDescription(rs.getString(13));
					int orgId = rs.getInt(14);
					r.setOrganisationId(rs.wasNull() ? null : orgId);
					r.setOrganisationName(rs.getString(15));
					list.add(r);
				}
			}
		} catch (SQLException e) {
			logger.log(Level.SEVERE, "JDBC Error fetching filtered survey reports", e);
		}
		return list;
	}

	public void save(SurveyReport r) throws SQLException {
		if(r.getItemId() == null) {
			// New record: let PostgreSQL serial sequence generate item_id
			String insertSql = "INSERT INTO public.survey_report " +
				"(data_set_id, survey_ref, \"Type\", \"Element Type\", \"Location\", \"Description\", " +
				"\"Maintenance Required\", \"Priority\", \"Tranche\", \"Notes\", organisation_id) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

			try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
				ps.setInt(1, r.getDataSetId());
				ps.setString(2, r.getSurveyRef().trim());
				ps.setString(3, trimOrNull(r.getType()));
				ps.setString(4, r.getElementType().trim());
				ps.setString(5, r.getLocation().trim());
				ps.setString(6, r.getDescription().trim());
				ps.setString(7, r.getMaintenanceRequired().trim());
				if(r.getPriority() != null) {
					ps.setBoolean(8, r.getPriority());
				} else {
					ps.setNull(8, Types.BOOLEAN);
				}
				ps.setString(9, trimOrNull(r.getTranche()));
				ps.setString(10, trimOrNull(r.getNotes()));
				if(r.getOrganisationId() != null) {
					ps.setInt(11, r.getOrganisationId());
				} else {
					ps.setNull(11, Types.INTEGER);
				}
				ps.executeUpdate();

				try (ResultSet keys = ps.getGeneratedKeys()) {
					if(keys.next()) {
						r.setItemId(keys.getInt(1));
					}
				}
			}
		} else {
			// Existing record: update by composite primary key (data_set_id, item_id)
			String updateSql = "UPDATE public.survey_report SET " +
				"survey_ref = ?, " +
				"\"Type\" = ?, " +
				"\"Element Type\" = ?, " +
				"\"Location\" = ?, " +
				"\"Description\" = ?, " +
				"\"Maintenance Required\" = ?, " +
				"\"Priority\" = ?, " +
				"\"Tranche\" = ?, " +
				"\"Notes\" = ?, " +
				"organisation_id = ? " +
				"WHERE data_set_id = ? AND item_id = ?";

			try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(updateSql)) {
				ps.setString(1, r.getSurveyRef());
				ps.setString(2, trimOrNull(r.getType()));
				ps.setString(3, r.getElementType().trim());
				ps.setString(4, r.getLocation().trim());
				ps.setString(5, r.getDescription().trim());
				ps.setString(6, r.getMaintenanceRequired().trim());
				if(r.getPriority() != null) {
					ps.setBoolean(7, r.getPriority());
				} else {
					ps.setNull(7, Types.BOOLEAN);
				}
				ps.setString(8, trimOrNull(r.getTranche()));
				ps.setString(9, trimOrNull(r.getNotes()));
				if(r.getOrganisationId() != null) {
					ps.setInt(10, r.getOrganisationId());
				} else {
					ps.setNull(10, Types.INTEGER);
				}
				ps.setInt(11, r.getDataSetId());
				ps.setInt(12, r.getItemId());
				ps.executeUpdate();
			}
		}
	}

	public int importSurveyDataSet(String dataSetName, String dataSetDescription, Integer organisationId, List < SurveyReport > records) throws SQLException {
		String insertDataSetSql = "INSERT INTO public.survey_data_set (data_set_name, data_set_description, organisation_id) VALUES (?, ?, ?)";
		String insertReportSql = "INSERT INTO public.survey_report " +
			"(data_set_id, survey_ref, \"Type\", \"Element Type\", \"Location\", \"Description\", " +
			"\"Maintenance Required\", \"Priority\", \"Tranche\", \"Notes\", organisation_id) " +
			"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		Connection conn = null;
		try {
			conn = getConnection();
			conn.setAutoCommit(false);

			int generatedDataSetId;
			try (PreparedStatement psDs = conn.prepareStatement(insertDataSetSql, Statement.RETURN_GENERATED_KEYS)) {
				psDs.setString(1, dataSetName.trim());
				psDs.setString(2, dataSetDescription.trim());
				if(organisationId != null) {
					psDs.setInt(3, organisationId);
				} else {
					psDs.setNull(3, Types.INTEGER);
				}
				psDs.executeUpdate();
				try (ResultSet rs = psDs.getGeneratedKeys()) {
					if(rs.next()) {
						generatedDataSetId = rs.getInt(1);
					} else {
						throw new SQLException("Creating survey data set failed, no ID obtained.");
					}
				}
			}
			try (PreparedStatement psRep = conn.prepareStatement(insertReportSql)) {
				for(SurveyReport r: records) {
					psRep.setInt(1, generatedDataSetId);
					psRep.setString(2, r.getSurveyRef());
					psRep.setString(3, trimOrNull(r.getType()));
					psRep.setString(4, r.getElementType().trim());
					psRep.setString(5, r.getLocation().trim());
					psRep.setString(6, r.getDescription().trim());
					psRep.setString(7, r.getMaintenanceRequired().trim());
					if(r.getPriority() != null) {
						psRep.setBoolean(8, r.getPriority());
					} else {
						psRep.setNull(8, Types.BOOLEAN);
					}
					psRep.setString(9, trimOrNull(r.getTranche()));
					psRep.setString(10, trimOrNull(r.getNotes()));
					if(organisationId != null) {
						psRep.setInt(11, organisationId);
					} else {
						psRep.setNull(11, Types.INTEGER);
					}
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
				} catch (SQLException ex) {
					logger.log(Level.SEVERE, "Rollback failed during survey import", ex);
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
}
