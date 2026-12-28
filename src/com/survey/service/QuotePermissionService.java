package com.survey.service;

import com.survey.model.QuoteFieldPermission;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class QuotePermissionService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(QuotePermissionService.class.getName());

    public record FieldDefinition(String key, String label, boolean hasTableColumn, boolean hasFormField) {}

    public static final List<FieldDefinition> FIELD_DEFINITIONS = List.of(
        new FieldDefinition("contractor",    "Contractor",        true,  true),
        new FieldDefinition("quoteDate",     "Quote Date",        true,  true),
        new FieldDefinition("quoteTitle",    "Quote Title",       true,  true),
        new FieldDefinition("quoteOption",   "Quote Option",      true,  true),
        new FieldDefinition("price",         "Price",             true,  true),
        new FieldDefinition("dataSet",       "Data Set",          true,  true),
        new FieldDefinition("quoteActive",   "Status: Active",    true,  true),
        new FieldDefinition("quoteAccepted", "Status: Accepted",  true,  true),
        new FieldDefinition("quoteBody",     "Quote Details",     false, true),
        new FieldDefinition("photos",        "Photographs",       true,  true)
    );

    public List<QuoteFieldPermission> getPermissionsForRole(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return Collections.emptyList();
        }
        String normalizedRole = roleName.trim().toUpperCase();
        Map<String, boolean[]> stored = new LinkedHashMap<>();

        String sql = "SELECT field_key, table_visible, form_visible " +
                     "FROM public.role_quote_field_permission " +
                     "WHERE role_name = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, normalizedRole);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stored.put(
                        rs.getString("field_key"),
                        new boolean[]{ rs.getBoolean("table_visible"), rs.getBoolean("form_visible") }
                    );
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading quote field permissions for role: " + normalizedRole, e);
        }

        List<QuoteFieldPermission> result = new ArrayList<>();
        for (FieldDefinition def : FIELD_DEFINITIONS) {
            boolean[] flags = stored.get(def.key());
            boolean tableVis = def.hasTableColumn() && (flags == null || flags[0]);
            boolean formVis = def.hasFormField() && (flags == null || flags[1]);
            result.add(new QuoteFieldPermission(
                normalizedRole,
                def.key(),
                def.label(),
                def.hasTableColumn(),
                def.hasFormField(),
                tableVis,
                formVis
            ));
        }
        return result;
    }

    public Map<String, QuoteFieldPermission> getPermissionMapForRole(String roleName) {
        Map<String, QuoteFieldPermission> map = new LinkedHashMap<>();
        for (QuoteFieldPermission perm : getPermissionsForRole(roleName)) {
            map.put(perm.getFieldKey(), perm);
        }
        return map;
    }

    public void savePermissionsForRole(String roleName, List<QuoteFieldPermission> permissions) throws SQLException {
        if (roleName == null || roleName.isBlank()) {
            throw new SQLException("A target role must be selected.");
        }
        String normalizedRole = roleName.trim().toUpperCase();
        if ("ADMIN".equals(normalizedRole)) {
            throw new SQLException("ADMIN role permissions cannot be restricted.");
        }

        String upsertSql =
            "INSERT INTO public.role_quote_field_permission (role_name, field_key, table_visible, form_visible) " +
            "VALUES (?, ?, ?, ?) " +
            "ON CONFLICT (role_name, field_key) DO UPDATE SET " +
            "table_visible = EXCLUDED.table_visible, " +
            "form_visible = EXCLUDED.form_visible";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                for (QuoteFieldPermission perm : permissions) {
                    ps.setString(1, normalizedRole);
                    ps.setString(2, perm.getFieldKey());
                    ps.setBoolean(3, perm.isHasTableColumn() && perm.isTableVisible());
                    ps.setBoolean(4, perm.isHasFormField() && perm.isFormVisible());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Rollback failed saving quote permissions", ex);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    logger.log(Level.WARNING, "Failed to close connection", ex);
                }
            }
        }
    }
}
