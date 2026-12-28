package com.survey.controller;

import com.survey.model.QuoteFieldPermission;
import com.survey.model.Role;
import com.survey.service.QuotePermissionService;
import com.survey.service.RoleService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Named("quotePermissionController")
@ViewScoped
public class QuotePermissionController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private RoleService roleService;

    @Inject
    private QuotePermissionService permissionService;

    @Inject
    private LoginController loginController;

    private List<Role> configurableRoles;
    private String selectedRoleName;
    private List<QuoteFieldPermission> permissions;

    @PostConstruct
    public void init() {
        List<Role> activeRoles = roleService.findActiveRoles();
        if (activeRoles != null) {
            this.configurableRoles = activeRoles.stream()
                .filter(r -> !r.isAdmin() && !"ADMIN".equalsIgnoreCase(r.getRoleName()))
                .collect(Collectors.toList());
        } else {
            this.configurableRoles = Collections.emptyList();
        }

        if (!this.configurableRoles.isEmpty()) {
            this.selectedRoleName = this.configurableRoles.get(0).getRoleName();
            loadPermissionsForSelectedRole();
        } else {
            this.permissions = Collections.emptyList();
        }
    }

    public void loadPermissionsForSelectedRole() {
        if (selectedRoleName == null || selectedRoleName.isBlank()) {
            this.permissions = Collections.emptyList();
            return;
        }
        this.permissions = permissionService.getPermissionsForRole(selectedRoleName);
    }

    public void setAllTableVisible(boolean visible) {
        if (permissions != null) {
            for (QuoteFieldPermission p : permissions) {
                if (p.isHasTableColumn()) {
                    p.setTableVisible(visible);
                }
            }
        }
    }

    public void setAllFormVisible(boolean visible) {
        if (permissions != null) {
            for (QuoteFieldPermission p : permissions) {
                if (p.isHasFormField()) {
                    p.setFormVisible(visible);
                }
            }
        }
    }

    public void savePermissions() {
        if (!loginController.isAdmin()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "Only ADMIN users can configure quote field permissions."));
            return;
        }
        if (selectedRoleName == null || selectedRoleName.isBlank()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "No Role Selected", "Please select a role first."));
            return;
        }
        try {
            permissionService.savePermissionsForRole(selectedRoleName, permissions);
            loadPermissionsForSelectedRole();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved",
                    "Quote field visibility permissions updated for role " + selectedRoleName + "."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save Failed", e.getMessage()));
        }
    }

    public List<Role> getConfigurableRoles() { return configurableRoles; }
    public String getSelectedRoleName() { return selectedRoleName; }
    public void setSelectedRoleName(String selectedRoleName) { this.selectedRoleName = selectedRoleName; }
    public List<QuoteFieldPermission> getPermissions() { return permissions; }
}
