package com.survey.service;

import com.survey.model.DataSet;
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

@ApplicationScoped
public class DataSetService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(DataSetService.class.getName());

    public List<DataSet> findActiveDataSets() {
        return findActiveDataSets(null);
    }

    public List<DataSet> findActiveDataSets(Integer organisationId) {
        List<DataSet> list = new ArrayList<>();
        boolean hasOrg = (organisationId != null);
        String sql = "SELECT ds.data_set_id, ds.data_set_name, ds.data_set_description, " +
                     "ds.start_date, ds.end_date, ds.organisation_id, o.organisation_name " +
                     "FROM public.survey_data_set ds " +
                     "LEFT JOIN public.organisation o ON ds.organisation_id = o.organisation_id " +
                     "WHERE ds.start_date <= CURRENT_DATE " +
                     "AND (ds.end_date IS NULL OR ds.end_date >= CURRENT_DATE) " +
                      (hasOrg ? "AND ds.organisation_id = ? " : "") +
                     "ORDER BY ds.data_set_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasOrg) {
                ps.setInt(1, organisationId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDataSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "JDBC Error fetching active data sets", e);
        }
        return list;
    }

    public List<DataSet> findAllDataSets() {
        return findAllDataSets(null);
    }

    public List<DataSet> findAllDataSets(Integer organisationId) {
        List<DataSet> list = new ArrayList<>();
        boolean hasOrg = (organisationId != null);
        String sql = "SELECT ds.data_set_id, ds.data_set_name, ds.data_set_description, " +
                     "ds.start_date, ds.end_date, ds.organisation_id, o.organisation_name " +
                     "FROM public.survey_data_set ds " +
                     "LEFT JOIN public.organisation o ON ds.organisation_id = o.organisation_id " +
                     (hasOrg ? "WHERE ds.organisation_id = ? " : "") +
                     "ORDER BY ds.data_set_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             if (hasOrg) {
                 ps.setInt(1, organisationId);
             }
             try (ResultSet rs = ps.executeQuery()) {
                 while (rs.next()) {
                     list.add(mapDataSet(rs));
                 }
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
}
