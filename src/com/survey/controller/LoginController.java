package com.survey.controller;

import com.survey.model.Role;
import com.survey.model.User;
import com.survey.service.OrganisationService;
import com.survey.service.RoleService;
import com.survey.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class LoginController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private UserService userService;

    @Inject
    private OrganisationService organisationService;

    @Inject
    private RoleService roleService;

    private String username;
    private String password;
    private User currentUser;
    private Role currentRole;
    private Integer selectedOrganisationId;

    @PostConstruct
    public void init() {
        var orgs = organisationService.findActiveOrganisations();
        if (orgs != null && !orgs.isEmpty()) {
            this.selectedOrganisationId = orgs.get(0).getOrganisationId();
        }
    }

    public String login() {
        User authenticatedUser = userService.authenticate(selectedOrganisationId, username, password);

        if (authenticatedUser == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", "Invalid organisation, credentials, or inactive account."));
            return null;
        }

        String status = authenticatedUser.getStatus();

        if ("DEACTIVATED".equalsIgnoreCase(status)) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", "Your account is Inactive"));
            return null;
        }

        if ("REQUESTED".equalsIgnoreCase(status)) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", "Account is waiting for Authorization"));
            return null;
        }

        if (!"ACTIVE".equalsIgnoreCase(status)) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", "Invalid organisation, credentials, or inactive account."));
            return null;
        }

        this.currentUser = authenticatedUser;
        this.currentRole = roleService.findByRoleName(authenticatedUser.getRole());
        this.password = null; // Clear password from memory
        return "/index.xhtml?faces-redirect=true";
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentRole != null && currentRole.isAdmin();
    }

    public boolean isCanEdit() {
        return currentRole != null && (currentRole.isCanEdit() || currentRole.isAdmin());
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Role getCurrentRole() {
        return currentRole;
    }

    public Integer getSelectedOrganisationId() {
        return selectedOrganisationId;
    }
    public void setSelectedOrganisationId(Integer selectedOrganisationId) {
        this.selectedOrganisationId = selectedOrganisationId;
    }
}
