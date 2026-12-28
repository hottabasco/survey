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
        String sql = "SELECT role_name, description, display_order, active " +
                     "FROM public.role " +
                     "WHERE active = true " +
                     "ORDER BY display_order ASC, role_name ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Role(
                    rs.getString("role_name"),
                    rs.getString("description"),
                    rs.getInt("display_order"),
                    rs.getBoolean("active")
                ));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading active roles", e);
        }
        return list;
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
}
