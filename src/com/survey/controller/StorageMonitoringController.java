package com.survey.controller;

import com.survey.model.StorageLogEntry;
import com.survey.service.StorageMonitoringService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.time.OffsetDateTime;

@Named("storageMonitoringController")
@ViewScoped
public class StorageMonitoringController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private StorageMonitoringService monitoringService;

    @Inject
    private LoginController loginController;

    private List<StorageLogEntry> logs = new ArrayList<>();
    private StorageLogEntry selectedLog;

    @PostConstruct
    public void init() {
        if (loginController != null && loginController.isAdmin()) {
            loadLogs();
        }
    }

    public void loadLogs() {
        if (loginController == null || !loginController.isAdmin()) {
            return;
        }
        try {
            this.logs = monitoringService.findRecentLogs(60);
            if (!this.logs.isEmpty()) {
                if (this.selectedLog == null) {
                    this.selectedLog = this.logs.get(0);
                } else {
                    Integer currentId = this.selectedLog.getLogId();
                    this.selectedLog = this.logs.stream()
                        .filter(l -> currentId != null && currentId.equals(l.getLogId()))
                        .findFirst()
                        .orElse(this.logs.get(0));
                }
            } else {
                this.selectedLog = null;
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Load Failed", e.getMessage()));
        }
    }

    public void runManualCheck() {
        if (loginController == null || !loginController.isAdmin()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "Only ADMIN users may trigger a storage check."));
            return;
        }
        monitoringService.runMonitoringAndLog();
        this.selectedLog = null;
        loadLogs();
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Monitoring Complete", "Storage and database usage snapshot recorded."));
    }

    public List<StorageLogEntry> getLogs() { return logs; }
    public StorageLogEntry getSelectedLog() { return selectedLog; }
    public void setSelectedLog(StorageLogEntry selectedLog) { this.selectedLog = selectedLog; }
    public String getSystemUptime() { return monitoringService.getSystemUptime(); }
    public String getTomeeUptime() { return monitoringService.getTomeeUptime(); }
    public String getPostgresUptime() { return monitoringService.getPostgresUptime(); }
    public OffsetDateTime getLastDatabaseModified() { return monitoringService.getLastDatabaseModified(); }
    public OffsetDateTime getLastDatabaseBackup() { return monitoringService.getLastDatabaseBackup(); }

}

