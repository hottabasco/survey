package com.survey.service;

import com.survey.model.Organisation;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class OrganisationService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(OrganisationService.class.getName());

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

