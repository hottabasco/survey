package com.survey.controller;

import com.survey.model.Organisation;
import com.survey.model.Role;
import com.survey.model.User;
import com.survey.service.OrganisationService;
import com.survey.service.RoleService;
import com.survey.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@ViewScoped
public class RequestAccountController implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(RequestAccountController.class.getName());

    @Inject
    private UserService userService;

    @Inject
    private OrganisationService organisationService;

    @Inject
    private RoleService roleService;

    private User newUser;
    private String confirmPassword;
    private List<Organisation> activeOrganisations;
    private List<Role> availableRoles;
    private boolean submitted = false;

    @PostConstruct
    public void init() {
        List<Organisation> orgs = organisationService.findActiveOrganisations();
        this.activeOrganisations = (orgs != null) ? orgs : Collections.emptyList();
        List<Role> roles = roleService.findActiveRoles();
        this.availableRoles = (roles != null) ? roles : Collections.emptyList();
        resetForm();
    }

    public void resetForm() {
        this.newUser = new User();
        this.newUser.setRole(roleService.getDefaultRoleName());
        this.newUser.setStatus("REQUESTED");
        if (!activeOrganisations.isEmpty()) {
            this.newUser.setOrganisationId(activeOrganisations.get(0).getOrganisationId());
        }
        this.confirmPassword = null;
        this.submitted = false;
    }

    public void submitRequest() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        String pwd = (newUser.getPlainPassword() != null) ? newUser.getPlainPassword().trim() : "";
        String confirm = (confirmPassword != null) ? confirmPassword.trim() : "";

        if (pwd.length() < 8) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Invalid Password", "Password must be at least 8 characters long."));
            return;
        }

        if (!pwd.equals(confirm)) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Password Mismatch", "Password and Confirm Password do not match."));
            return;
        }

        Set<String> validRoles = roleService.getValidRoleNames();
        if (newUser.getRole() == null || !validRoles.contains(newUser.getRole().toUpperCase())) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Invalid Role", "Please select a valid role."));
            return;
        }

        try {
            newUser.setRole(newUser.getRole().toUpperCase());
            newUser.setStatus("REQUESTED");
            userService.requestNewAccount(newUser, buildBaseUrl(ctx));
            this.newUser.setPlainPassword(null);
            this.confirmPassword = null;
            this.submitted = true;
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Request Submitted", "Your account request has been submitted and is waiting for Administrator authorization."));
        } catch (Exception e) {
            logger.log(Level.WARNING, "Account request failed", e);
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Request Failed", e.getMessage()));
        }
    }

    private String buildBaseUrl(FacesContext ctx) {
        ExternalContext ext = ctx.getExternalContext();
        HttpServletRequest req = (HttpServletRequest) ext.getRequest();

        String forwardedProto = req.getHeader("X-Forwarded-Proto");
        String scheme = (forwardedProto != null && !forwardedProto.isBlank()) ? forwardedProto : req.getScheme();

        String forwardedHost = req.getHeader("X-Forwarded-Host");
        if (forwardedHost != null && !forwardedHost.isBlank()) {
            return scheme + "://" + forwardedHost + req.getContextPath();
        }

        int port = req.getServerPort();
        boolean isDefaultPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                || ("https".equalsIgnoreCase(scheme) && port == 443);

        return scheme + "://" + req.getServerName() + (isDefaultPort ? "" : ":" + port) + req.getContextPath();
    }

    public User getNewUser() { return newUser; }
    public void setNewUser(User newUser) { this.newUser = newUser; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }

    public List<Organisation> getActiveOrganisations() { return activeOrganisations; }
    public List<Role> getAvailableRoles() { return availableRoles; }
    public boolean isSubmitted() { return submitted; }
}
