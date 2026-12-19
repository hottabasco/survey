package com.survey.controller;

import com.survey.service.UserService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@ViewScoped
public class ChangePasswordController implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(ChangePasswordController.class.getName());

    @Inject
    private UserService userService;

    @Inject
    private LoginController loginController;

    private String currentPassword;
    private String newPassword;
    private String confirmPassword;

    public void prepareDialog() {
        clearFields();
    }

    public void submitChangePassword() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        if (!loginController.isLoggedIn() || loginController.getCurrentUser() == null) {
            ctx.validationFailed();
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Session Expired", "Please sign in again."));
            clearFields();
            return;
        }

        String curr = (currentPassword != null) ? currentPassword.trim() : "";
        String next = (newPassword != null) ? newPassword.trim() : "";
        String conf = (confirmPassword != null) ? confirmPassword.trim() : "";

        if (next.length() < 8) {
            ctx.validationFailed();
            ctx.addMessage("changePwdForm:changePwdMessages", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Invalid Password", "New password must be at least 8 characters long."));
            return;
        }

        if (!next.equals(conf)) {
            ctx.validationFailed();
            ctx.addMessage("changePwdForm:changePwdMessages", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Password Mismatch", "New password and confirmation do not match."));
            return;
        }

        if (curr.equals(next)) {
            ctx.validationFailed();
            ctx.addMessage("changePwdForm:changePwdMessages", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Invalid Password", "New password must be different from your current password."));
            return;
        }

        try {
            boolean updated = userService.changePassword(
                loginController.getCurrentUser().getUsrId(), curr, next);

            clearFields();

            if (updated) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Password Updated", "Your password has been changed successfully."));
            } else {
                ctx.validationFailed();
                ctx.addMessage("changePwdForm:changePwdMessages", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Incorrect Password", "Your current password is incorrect."));
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error changing password", e);
            ctx.validationFailed();
            clearFields();
            ctx.addMessage("changePwdForm:changePwdMessages", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Error", e.getMessage()));
        }
    }

    private void clearFields() {
        this.currentPassword = null;
        this.newPassword = null;
        this.confirmPassword = null;
    }

    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}

