package com.survey.controller;

import com.survey.model.Organisation;
import com.survey.service.OrganisationService;
import com.survey.service.UserService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class PasswordResetController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private UserService userService;

    @Inject
    private OrganisationService organisationService;

    // Forgot Password dialog fields
    private Integer selectedOrganisationId;
    private String accountName;

    // Reset Password page fields
    private String token;
    private boolean tokenValid;
    private boolean resetCompleted;
    private String newPassword;
    private String confirmPassword;

    public List<Organisation> getActiveOrganisations() {
        return organisationService.findActiveOrganisations();
    }

    public void submitForgotPassword() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        jakarta.servlet.http.HttpServletRequest req =
            (jakarta.servlet.http.HttpServletRequest) ctx.getExternalContext().getRequest();

        String forwardedProto = req.getHeader("X-Forwarded-Proto");
        String scheme = (forwardedProto != null && !forwardedProto.isBlank()) ? forwardedProto : req.getScheme();

        String forwardedHost = req.getHeader("X-Forwarded-Host");
        String hostAndPort;
        if (forwardedHost != null && !forwardedHost.isBlank()) {
            hostAndPort = forwardedHost;
        } else {
            int port = req.getServerPort();
            boolean isDefaultPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                                 || ("https".equalsIgnoreCase(scheme) && port == 443);
            hostAndPort = req.getServerName() + (isDefaultPort ? "" : ":" + port);
        }

        String baseUrl = scheme + "://" + hostAndPort + req.getContextPath();

        userService.requestPasswordReset(selectedOrganisationId, accountName, baseUrl);

        ctx.addMessage("loginForm:messages",
            new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Reset Link Sent",
                "If an active account with a registered email exists for that organisation, a password reset link has been sent."));

        this.accountName = null;
        this.selectedOrganisationId = null;
    }

    public void validateTokenOnLoad() {
        if (!resetCompleted) {
            this.tokenValid = userService.isResetTokenValid(token);
        }
    }

    public void completePasswordReset() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        if (newPassword == null || newPassword.trim().length() < 8) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Weak Password", "New password must be at least 8 characters long."));
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Mismatch", "New password and confirmation do not match."));
            return;
        }

        boolean success = userService.resetPasswordWithToken(token, newPassword);
        this.newPassword = null;
        this.confirmPassword = null;

        if (success) {
            this.resetCompleted = true;
            this.tokenValid = false;
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Password Updated", "Your password has been reset. You can now sign in."));
        } else {
            this.tokenValid = false;
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Invalid or Expired Link", "This password reset link is invalid or has expired. Please request a new one."));
        }
    }

    // Getters and Setters
    public Integer getSelectedOrganisationId() { return selectedOrganisationId; }
    public void setSelectedOrganisationId(Integer selectedOrganisationId) { this.selectedOrganisationId = selectedOrganisationId; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public boolean isTokenValid() { return tokenValid; }
    public boolean isResetCompleted() { return resetCompleted; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}

