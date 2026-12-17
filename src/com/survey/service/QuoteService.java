package com.survey.service;

import com.survey.model.Quote;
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
public class QuoteService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(QuoteService.class.getName());

    public List<Quote> findAllQuotes(Integer organisationId) {
        List<Quote> list = new ArrayList<>();
        if (organisationId == null) {
            return list;
        }
        String sql = """
            SELECT q.quote_id, q.contractor_id, q.contractor_name, q.quote_title,
                   q.quote_date, q.quote_option, q.quote_body, q.data_set_id,
                   q.data_set_name, q.tranche, q.quote_active, q.quote_accepted,
                   q.price, q.organisation_id
            FROM public.quote q
            WHERE q.organisation_id = ?
            ORDER BY LOWER(quote_title) ASC NULLS LAST,
                LOWER(contractor_name) ASC NULLS LAST,
                LOWER(quote_option) ASC NULLS LAST
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, organisationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Quote q = new Quote();
                    q.setQuoteId(rs.getInt("quote_id"));
                    q.setContractorId(rs.getInt("contractor_id"));
                    q.setContractorName(rs.getString("contractor_name"));
                    q.setQuoteTitle(rs.getString("quote_title"));
                    Date qd = rs.getDate("quote_date");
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
                    q.setOrganisationId(rs.getObject("organisation_id", Integer.class));
                    list.add(q);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching quotes", e);
        }
        return list;
    }

    public void saveQuote(Quote q) throws SQLException {
        if (q.getOrganisationId() == null) {
            throw new SQLException("Organisation ID is required to save a quote.");
        }
        try (Connection conn = getConnection()) {
            String resolvedContractorName = resolveContractorName(conn, q.getContractorId(), q.getOrganisationId());
            if (resolvedContractorName == null) {
                throw new SQLException("Selected contractor could not be found for this organisation.");
            }
            String resolvedDataSetName = (q.getDataSetId() != null)
                ? resolveDataSetName(conn, q.getDataSetId(), q.getOrganisationId())
                : null;
            if (q.getQuoteId() == null) {
                String sql = """
                    INSERT INTO public.quote (
                        contractor_id, contractor_name, quote_title, quote_date,
                        quote_option, quote_body, data_set_id, data_set_name,
                        tranche, quote_active, quote_accepted, price, organisation_id
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING quote_id
                    """;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    setQuoteParams(ps, q, resolvedContractorName, resolvedDataSetName);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            q.setQuoteId(rs.getInt("quote_id"));
                        }
                    }
                }
            } else {
                String sql = """
                    UPDATE public.quote SET
                        contractor_id = ?, contractor_name = ?, quote_title = ?, quote_date = ?,
                        quote_option = ?, quote_body = ?, data_set_id = ?, data_set_name = ?,
                        tranche = ?, quote_active = ?, quote_accepted = ?, price = ?,
                        organisation_id = ?
                    WHERE quote_id = ? AND organisation_id = ?
                    """;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    setQuoteParams(ps, q, resolvedContractorName, resolvedDataSetName);
                    ps.setInt(14, q.getQuoteId());
                    ps.setInt(15, q.getOrganisationId());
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
        ps.setInt(13, q.getOrganisationId());
    }

    private String resolveContractorName(Connection conn, Integer contractorId, Integer organisationId) throws SQLException {
        if (contractorId == null || organisationId == null) return null;
        String sql = "SELECT business_name FROM public.contractor WHERE contractor_id = ? AND organisation_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contractorId);
            ps.setInt(2, organisationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("business_name") : null;
            }
        }
    }

    private String resolveDataSetName(Connection conn, Integer dataSetId, Integer organisationId) throws SQLException {
        if (dataSetId == null) return null;
        String sql = "SELECT data_set_name FROM public.survey_data_set WHERE data_set_id = ? AND organisation_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dataSetId);
            ps.setInt(2, organisationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("data_set_name") : null;
            }
        }
    }

    public void deleteQuote(Integer quoteId, Integer organisationId) throws SQLException {
        if (quoteId == null || organisationId == null) {
            return;
        }
        String sql = "DELETE FROM public.quote WHERE quote_id = ? AND organisation_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            ps.setInt(2, organisationId);
            ps.executeUpdate();
        }
    }
}

