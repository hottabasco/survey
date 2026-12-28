package com.survey.controller;

import com.survey.model.User;
import com.survey.service.RoleService;
import com.survey.service.UserService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

@Named
@RequestScoped
public class UserImportController {

    private static final Logger logger = Logger.getLogger(UserImportController.class.getName());
    private static final Set<String> VALID_STATUSES = Set.of("REQUESTED", "ACTIVE", "DEACTIVATED");

    @Inject
    private UserService userService;

    @Inject
    private RoleService roleService;

    @Inject
    private LoginController loginController;

    @Inject
    private UserController userController;

    private UploadedFile csvFile;

    public void uploadAndImport() {
        if (!loginController.isAdmin()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Access Denied", "Only ADMIN users can import user accounts");
            return;
        }

        if (csvFile == null || csvFile.getSize() == 0) {
            addMsg(FacesMessage.SEVERITY_ERROR, "File Error", "Please select a valid, non-empty CSV file.");
            return;
        }

        Set<String> validRoles = roleService.getValidRoleNames();
        String allowedRolesDisplay = String.join(", ", validRoles);
        List<User> parsedUsers = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(csvFile.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int lineNum = 0;

            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> cols = parseCsvLine(line);

                // Skip header row if first or second column matches common header names
                if (lineNum == 1 && isHeaderRow(cols)) {
                    continue;
                }

                if (cols.size() < 10) {
                    throw new IllegalArgumentException("Line " + lineNum + " has fewer than 10 columns.");
                }

                User u = new User();
                u.setAccountName(emptyToNull(cols.get(0)));
                u.setFirstName(requireNonEmpty(cols.get(1), "First Name", lineNum));
                u.setLastName(requireNonEmpty(cols.get(2), "Last Name", lineNum));

                String role = requireNonEmpty(cols.get(3), "Role", lineNum).toUpperCase();
                if (!validRoles.contains(role)) {
                    throw new IllegalArgumentException("Line " + lineNum + ": 'Role' must be one of [" + allowedRolesDisplay + "] (found '" + role + "').");
                }
                u.setRole(role);

                u.setPlainPassword(requireNonEmpty(cols.get(4), "Password", lineNum));

                String startStr = emptyToNull(cols.get(5));
                u.setStartDate(startStr != null ? parseDate(startStr, "Start Date", lineNum) : LocalDate.now());

                String endStr = emptyToNull(cols.get(6));
                u.setEndDate(endStr != null ? parseDate(endStr, "End Date", lineNum) : null);

                String orgStr = requireNonEmpty(cols.get(7), "Organisation ID", lineNum);
                try {
                    u.setOrganisationId(Integer.parseInt(orgStr));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Line " + lineNum + ": 'Organisation ID' must be a valid integer.");
                }

                String emailStr = requireNonEmpty(cols.get(8), "Email Address", lineNum);
                if (emailStr != null && !emailStr.matches("^[^@\\s]+@([^@\\s.]+\\.)+[^@\\s.]+$")) {
                    throw new IllegalArgumentException("Line " + lineNum + ": 'Email Address' is not a valid email format.");
                }
                u.setEmailAddress(emailStr);
                String status = requireNonEmpty(cols.get(9), "Status", lineNum).toUpperCase();
                if (!VALID_STATUSES.contains(status)) {
                    throw new IllegalArgumentException("Line " + lineNum + ": 'Status' must be REQUESTED, ACTIVE, or DEACTIVATED (found '" + status + "').");
                }
                u.setStatus(status);
                parsedUsers.add(u);
            }

            if (parsedUsers.isEmpty()) {
                addMsg(FacesMessage.SEVERITY_ERROR, "Import Abandoned", "The CSV file contained no user rows.");
                return;
            }

            int count = userService.importUsers(parsedUsers);
            userController.loadUsers();
            addMsg(FacesMessage.SEVERITY_INFO, "Import Complete", "Successfully loaded " + count + " user(s).");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "User CSV Import failed", e);
            addMsg(FacesMessage.SEVERITY_ERROR, "Import Abandoned", "Unable to read or load CSV: " + e.getMessage());
        }
    }

    private boolean isHeaderRow(List<String> cols) {
        if (cols.size() < 2) return false;
        String c0 = cols.get(0).trim().toLowerCase();
        String c1 = cols.get(1).trim().toLowerCase();
        return c0.equals("account_name") || c0.equals("account name")
            || c1.equals("first_name") || c1.equals("first name");
    }

    private LocalDate parseDate(String s, String fieldName, int lineNum) {
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Line " + lineNum + ": '" + fieldName + "' must be in YYYY-MM-DD format.");
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }

    private String emptyToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private String requireNonEmpty(String s, String fieldName, int lineNum) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Line " + lineNum + ": '" + fieldName + "' is required.");
        }
        return s.trim();
    }

    private void addMsg(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public UploadedFile getCsvFile() { return csvFile; }
    public void setCsvFile(UploadedFile csvFile) { this.csvFile = csvFile; }

    public StreamedContent getSampleCsvFile() {
        String sampleCsv =
            "account_name,first_name,last_name,role,password,start_date,end_date,organisation_id,email_address,status\n" +
            "jdoe,Jane,Doe,EDITOR,Welcome123!,2026-12-05,,1,jane.doe@example.com,ACTIVE\n" +
            "asmith,Alex,Smith,ADMIN,SecretPass99,,2027-12-31,1,alex.smith@example.com,ACTIVE\n" +
            "bwilson,Bob,Wilson,VIEWER,ReadOnly2026,,,1,bob.wilson@example.com,REQUESTED\n";

        byte[] bytes = sampleCsv.getBytes(StandardCharsets.UTF_8);
        return DefaultStreamedContent.builder()
            .name("users_sample.csv")
            .contentType("text/csv")
            .stream(() -> new ByteArrayInputStream(bytes))
            .build();
    }

    public StreamedContent getSpecTxtFile() {
        String validRolesList = String.join(", ", roleService.getValidRoleNames());
        String specText =
            "USER CSV UPLOAD SPECIFICATION\n" +
            "=============================\n\n" +
            "File Format:\n" +
            "- Encoding: UTF-8\n" +
            "- Extension: .csv\n" +
            "- Delimiter: Comma (,)\n" +
            "- Quoting: Standard double quotes (\"...\") for values containing commas; escape internal quotes as \"\"\n" +
            "- Header Row: Optional (Line 1 is skipped automatically if Col 1 is \"account_name\" or Col 2 is \"first_name\")\n" +
            "- Blank Lines: Ignored\n" +
            "- Transaction Behaviour: All-or-nothing (if any row fails validation, the entire import rolls back with a line-numbered error message)\n" +
            "- Note: Do NOT include usr_id; it is auto-generated by the database.\n\n" +
            "Columns (10 required per row):\n\n" +
            "1. account_name    - Optional; login username (NULL if blank). Example: jdoe\n" +
            "2. first_name      - Required; non-empty text. Example: Jane\n" +
            "3. last_name       - Required; non-empty text. Example: Doe\n" +
            "4. role            - Required; one of [" + validRolesList + "] (case-insensitive). Example: EDITOR\n" +
            "5. password        - Required; plain-text (hashed via BCrypt on import) or existing $2a$/$2b$/$2y$ hash. Example: Welcome123!\n" +
            "6. start_date      - Optional; YYYY-MM-DD (defaults to today if blank). Example: 2026-12-05\n" +
            "7. end_date        - Optional; YYYY-MM-DD (NULL / no expiry if blank). Example: 2027-12-31\n" +
            "8. organisation_id - Required; integer matching an existing organisation_id. Example: 1\n" +
            "9. email_address   - Required; valid email address for password resets. Example: jane.doe@example.com\n" +
            "10. status         - Required; REQUESTED, ACTIVE, or DEACTIVATED (case-insensitive). Example: ACTIVE\n\n" +
            "Example CSV Content:\n" +
            "account_name,first_name,last_name,role,password,start_date,end_date,organisation_id,email_address,status\n" +
            "jdoe,Jane,Doe,EDITOR,Welcome123!,2026-12-05,,1,jane.doe@example.com,ACTIVE\n" +
            "asmith,Alex,Smith,ADMIN,SecretPass99,,2027-12-31,1,alex.smith@example.com,ACTIVE\n" +
            "bwilson,Bob,Wilson,VIEWER,ReadOnly2026,,,1,bob.wilson@example.com,REQUESTED\n";

        byte[] bytes = specText.getBytes(StandardCharsets.UTF_8);
        return DefaultStreamedContent.builder()
            .name("user_csv_spec.txt")
            .contentType("text/plain")
            .stream(() -> new ByteArrayInputStream(bytes))
            .build();
    }
}
