package com.survey.service;

import com.survey.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class EmailService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(EmailService.class.getName());

    private Session createMailSession() {
        String host = getProperty("mail.smtp.host", "127.0.0.1");
        String port = getProperty("mail.smtp.port", "1025");
        boolean auth = Boolean.parseBoolean(getProperty("mail.smtp.auth", "false"));
        boolean starttls = Boolean.parseBoolean(getProperty("mail.smtp.starttls.enable", "false"));
        String username = getProperty("mail.smtp.user", "");
        String password = getProperty("mail.smtp.password", "");

        Properties mailProps = new Properties();
        mailProps.put("mail.smtp.host", host);
        mailProps.put("mail.smtp.port", port);
        mailProps.put("mail.smtp.auth", String.valueOf(auth));
        mailProps.put("mail.smtp.starttls.enable", String.valueOf(starttls));
        mailProps.put("mail.smtp.connectiontimeout", "10000");
        mailProps.put("mail.smtp.timeout", "10000");
        mailProps.put("mail.smtp.writetimeout", "10000");

        if (starttls) {
            mailProps.put("mail.smtp.starttls.required", "true");
            mailProps.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        }

        if (auth) {
            return Session.getInstance(mailProps, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
        }
        return Session.getInstance(mailProps);
    }

    public void sendPasswordResetEmail(String toEmail, String firstName, String rawToken, String baseUrl) throws MessagingException {
        String fromAddress = getProperty("mail.from", "noreply@survey.local");
        String cleanBaseUrl = baseUrl.replaceAll("/+$", "");
        Session session = createMailSession();

        String resetLink = cleanBaseUrl + "/reset-password.xhtml?token=" + rawToken;
        String greetingName = (firstName != null && !firstName.isBlank()) ? firstName.trim() : "User";

        String body = "Hello " + greetingName + ",\n\n"
                + "A password reset was requested for your Survey System account.\n"
                + "Click the link below to choose a new password (this link expires in 30 minutes):\n\n"
                + resetLink + "\n\n"
                + "If you did not request a password reset, you can safely ignore this email.\n";

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromAddress));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail.trim()));
        message.setSubject("Survey System - Password Reset Request");
        message.setText(body);

        Transport.send(message);
        logger.log(Level.INFO, "Password reset email dispatched to {0}", toEmail);
    }

    public void sendAccountRequestNotification(String adminEmail, String adminFirstName, User requestedUser, String organisationName, String baseUrl) throws MessagingException {
        String fromAddress = getProperty("mail.from", "noreply@survey.local");
        String cleanBaseUrl = baseUrl.replaceAll("/+$", "");
        Session session = createMailSession();

        String usersUrl = cleanBaseUrl + "/users.xhtml";
        String greetingName = (adminFirstName != null && !adminFirstName.isBlank()) ? adminFirstName.trim() : "Administrator";
        String orgDisplay = (organisationName != null && !organisationName.isBlank()) ? organisationName.trim() : "ID " + requestedUser.getOrganisationId();

        String body = "Hello " + greetingName + ",\n\n"
                + "A new user account request has been submitted for " + orgDisplay + " and is awaiting your authorization.\n\n"
                + "Account Details:\n"
                + "- Account Name: " + requestedUser.getAccountName().trim() + "\n"
                + "- Name: " + requestedUser.getFirstName().trim() + " " + requestedUser.getLastName().trim() + "\n"
                + "- Email: " + requestedUser.getEmailAddress().trim() + "\n"
                + "- Requested Role: " + requestedUser.getRole().trim() + "\n"
                + "- Status: REQUESTED\n\n"
                + "To review and activate this account, sign in and open User Accounts Management:\n"
                + usersUrl + "\n";

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromAddress));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(adminEmail.trim()));
        message.setSubject("Survey System - New Account Request (" + requestedUser.getAccountName().trim() + ")");
        message.setText(body);

        Transport.send(message);
        logger.log(Level.INFO, "Account request notification dispatched to admin {0}", adminEmail);
    }
}

