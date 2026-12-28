package com.survey.service;

import com.survey.model.Role;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class RoleService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(RoleService.class.getName());

    public List<Role> findActiveRoles() {
        List<Role> list = new ArrayList<>();
        String sql = "SELECT role_name, description, display_order, active, can_edit, is_admin " +
                     "FROM public.role " +
                     "WHERE active = true " +
                     "ORDER BY display_order ASC, role_name ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading active roles", e);
        }
        return list;
    }

    public Role findByRoleName(String roleName) {
        if (roleName == null || roleName.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT role_name, description, display_order, active, can_edit, is_admin " +
                     "FROM public.role " +
                     "WHERE role_name = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading role: " + roleName, e);
        }
        return null;
    }

    public Set<String> getValidRoleNames() {
        Set<String> names = new LinkedHashSet<>();
        for (Role r : findActiveRoles()) {
            if (r.getRoleName() != null) {
                names.add(r.getRoleName().trim().toUpperCase());
            }
        }
        return names;
    }

    public String getDefaultRoleName() {
        Set<String> valid = getValidRoleNames();
        if (valid.contains("VIEWER")) {
            return "VIEWER";
        }
        return valid.isEmpty() ? null : valid.iterator().next();
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        return new Role(
            rs.getString("role_name"),
            rs.getString("description"),
            rs.getInt("display_order"),
            rs.getBoolean("active"),
            rs.getBoolean("can_edit"),
            rs.getBoolean("is_admin")
        );
    }
}
