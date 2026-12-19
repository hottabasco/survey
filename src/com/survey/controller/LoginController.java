package com.survey.controller;

import com.survey.model.User;
import com.survey.service.UserService;
import com.survey.service.OrganisationService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import jakarta.annotation.PostConstruct;

@Named
@SessionScoped
public class LoginController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private UserService userService;

    @Inject
    private OrganisationService organisationService; 

    private String username;
    private String password;
    private User currentUser;
    private Integer selectedOrganisationId;

    @PostConstruct
    public void init() {
        var orgs = organisationService.findActiveOrganisations(); // Use exact method name from PasswordResetController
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
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public boolean isCanEdit() {
        if (currentUser == null || currentUser.getRole() == null) {
            return false;
        }
        String role = currentUser.getRole().toUpperCase();
        return "ADMIN".equals(role) || "EDITOR".equals(role);
    }

    public boolean isEditor() {
        return currentUser != null && "EDITOR".equalsIgnoreCase(currentUser.getRole());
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

    public Integer getSelectedOrganisationId() {
        return selectedOrganisationId;
    }
    public void setSelectedOrganisationId(Integer selectedOrganisationId) {
        this.selectedOrganisationId = selectedOrganisationId;
    }
}

