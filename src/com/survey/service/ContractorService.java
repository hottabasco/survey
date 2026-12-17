package com.survey.service;

import com.survey.model.Contractor;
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
public class ContractorService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(ContractorService.class.getName());

    public List<Contractor> findAllContractors(Integer organisationId) {
        List<Contractor> list = new ArrayList<>();
        if (organisationId == null) {
            return list;
        }
        String sql = """
            SELECT contractor_id, business_name, contact_name, trade, email_address,
                   phone, address, notes, start_date, end_date, organisation_id
            FROM public.contractor
            WHERE organisation_id = ?
            ORDER BY business_name ASC
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, organisationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapContractor(rs));
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching all contractors", e);
        }
        return list;
    }

    public List<Contractor> findActiveContractors(Integer organisationId) {
        List<Contractor> list = new ArrayList<>();
        if (organisationId == null) {
            return list;
        }
        String sql = """
            SELECT contractor_id, business_name, contact_name, trade, email_address,
                   phone, address, notes, start_date, end_date, organisation_id
            FROM public.contractor
            WHERE organisation_id = ?
              AND start_date <= CURRENT_DATE
              AND (end_date IS NULL OR end_date >= CURRENT_DATE)
            ORDER BY business_name ASC
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, organisationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapContractor(rs));
                }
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
        c.setOrganisationId(rs.getObject("organisation_id", Integer.class));
        return c;
    }

    public void saveContractor(Contractor c) throws SQLException {
        if (c.getOrganisationId() == null) {
            throw new SQLException("Organisation ID is required to save a contractor.");
        }
        if (c.getContractorId() == null) {
            String sql = """
                INSERT INTO public.contractor (
                    business_name, contact_name, trade, email_address,
                    phone, address, notes, start_date, end_date, organisation_id
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                setContractorParams(ps, c);
                ps.executeUpdate();
            }
        } else {
            String sql = """
                UPDATE public.contractor SET
                    business_name = ?, contact_name = ?, trade = ?, email_address = ?,
                    phone = ?, address = ?, notes = ?, start_date = ?, end_date = ?,
                    organisation_id = ?
                WHERE contractor_id = ? AND organisation_id = ?
                """;
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                setContractorParams(ps, c);
                ps.setInt(11, c.getContractorId());
                ps.setInt(12, c.getOrganisationId());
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
        ps.setInt(10, c.getOrganisationId());
    }

    public void deleteContractor(Integer contractorId, Integer organisationId) throws SQLException {
        if (contractorId == null || organisationId == null) {
            return;
        }
        String sql = "DELETE FROM public.contractor WHERE contractor_id = ? AND organisation_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contractorId);
            ps.setInt(2, organisationId);
            ps.executeUpdate();
        }
    }
}

