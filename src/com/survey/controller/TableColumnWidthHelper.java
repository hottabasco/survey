package com.survey.controller;

import com.survey.model.User;
import com.survey.service.UserService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.primefaces.event.ColumnResizeEvent;

public class TableColumnWidthHelper implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String tablePrefKey;
    private final LoginController loginController;
    private final UserService userService;
    private final Map<String, Integer> columnWidths = new HashMap<>();

    public TableColumnWidthHelper(String tablePrefKey, LoginController loginController, UserService userService) {
        this.tablePrefKey = tablePrefKey;
        this.loginController = loginController;
        this.userService = userService;
    }

    public void load() {
        this.columnWidths.clear();
        User user = loginController.getCurrentUser();
        if (user == null || user.getTableColumnWidths() == null || user.getTableColumnWidths().isBlank()) {
            return;
        }
        for (String tableEntry : user.getTableColumnWidths().split(";")) {
            int colonIdx = tableEntry.indexOf(':');
            if (colonIdx > 0 && tablePrefKey.equals(tableEntry.substring(0, colonIdx))) {
                String colsPart = tableEntry.substring(colonIdx + 1);
                for (String pair : colsPart.split(",")) {
                    int eqIdx = pair.indexOf('=');
                    if (eqIdx > 0) {
                        try {
                            String colKey = pair.substring(0, eqIdx).trim();
                            int width = Integer.parseInt(pair.substring(eqIdx + 1).trim());
                            if (width > 10) {
                                this.columnWidths.put(colKey, width);
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
                break;
            }
        }
    }

    public void onColumnResize(ColumnResizeEvent event) {
        User user = loginController.getCurrentUser();
        if (user == null || event == null || event.getColumn() == null) {
            return;
        }
        String clientId = event.getColumn().getClientId();
        String colKey = clientId.substring(clientId.lastIndexOf(':') + 1);
        int newWidth = event.getWidth();
        if (newWidth <= 10) {
            return;
        }

        this.columnWidths.put(colKey, newWidth);
        persist(user);
    }

    public void reset() {
        this.columnWidths.clear();
        User user = loginController.getCurrentUser();
        if (user != null) {
            persist(user);
        }
    }

    public int getColWidth(String colKey, int defaultWidth) {
        return this.columnWidths.getOrDefault(colKey, defaultWidth);
    }

    private void persist(User user) {
        Map<String, String> allTables = new LinkedHashMap<>();
        String existing = user.getTableColumnWidths();
        if (existing != null && !existing.isBlank()) {
            for (String entry : existing.split(";")) {
                int colonIdx = entry.indexOf(':');
                if (colonIdx > 0) {
                    allTables.put(entry.substring(0, colonIdx), entry.substring(colonIdx + 1));
                }
            }
        }

        if (this.columnWidths.isEmpty()) {
            allTables.remove(tablePrefKey);
        } else {
            String serializedCols = this.columnWidths.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(","));
            allTables.put(tablePrefKey, serializedCols);
        }

        String updatedPref = allTables.isEmpty() ? null : allTables.entrySet().stream()
            .map(e -> e.getKey() + ":" + e.getValue())
            .collect(Collectors.joining(";"));

        try {
            user.setTableColumnWidths(updatedPref);
            userService.updateTableColumnWidths(user.getUsrId(), updatedPref);
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", "Could not save column width preferences."));
        }
    }
}

