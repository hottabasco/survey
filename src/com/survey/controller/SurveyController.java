package com.survey.controller;

import com.survey.model.DataSet;
import com.survey.model.Organisation;
import com.survey.model.SurveyReport;
import com.survey.service.DataSetService;
import com.survey.service.OrganisationService;
import com.survey.service.SurveyReportService;
import com.survey.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.primefaces.PrimeFaces;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.event.ColumnResizeEvent;
import org.primefaces.event.data.PageEvent;

@Named("surveyController")
@ViewScoped
public class SurveyController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private SurveyReportService surveyReportService;

    @Inject
    private DataSetService dataSetService;

    @Inject
    private LoginController loginController;

    @Inject
    private OrganisationService organisationService;

    @Inject
    private UserService userService;

    private List<Organisation> organisations;
    private List<SurveyReport> reports;
    private List<DataSet> dataSets;
    private SurveyReport selectedReport;
    private String trancheFilter;
    private Integer selectedDataSetId;
    private String searchQuery;
    private boolean highPriorityOnly;
    private int first = 0;
    private int rows = 10;
    private TableColumnWidthHelper columnWidthHelper;

    // Automatically inherits settings from the "com.survey" parent logger
    private static final Logger logger = Logger.getLogger(SurveyController.class.getName());

    public List<Organisation> getOrganisations() {
        return organisations;
    }

    // Getters and Setters
    private Integer getUserOrganisationId() {
        return (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
    }

    public List<SurveyReport> getReports() {
        return reports;
    }

    public SurveyReport getSelectedReport() {
        return selectedReport;
    }

    public void setSelectedReport(SurveyReport selectedReport) {
        this.selectedReport = selectedReport;
    }

    public String getTrancheFilter() {
        return trancheFilter;
    }

    public void setTrancheFilter(String trancheFilter) {
        this.trancheFilter = trancheFilter;
    }

    public List<DataSet> getDataSets() {
        return dataSets;
    }

    public Integer getSelectedDataSetId() {
        return selectedDataSetId;
    }

    public void setSelectedDataSetId(Integer selectedDataSetId) {
        this.selectedDataSetId = selectedDataSetId;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public boolean isHighPriorityOnly() {
        return highPriorityOnly;
    }

    public void setHighPriorityOnly(boolean highPriorityOnly) {
        this.highPriorityOnly = highPriorityOnly;
    }

    public int getFirst() {
        return first;
    }

    public void setFirst(int first) {
        this.first = first;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public void onPage(PageEvent event) {
        if (event.getComponent() instanceof DataTable table) {
            this.first = table.getFirst();
            this.rows = table.getRows();
        } else {
            this.first = event.getPage() * this.rows;
        }
    }

    public boolean isAnyFilterActive() {
        return selectedDataSetId != null
            || (trancheFilter != null && !trancheFilter.trim().isEmpty())
            || (searchQuery != null && !searchQuery.trim().isEmpty())
            || highPriorityOnly;
    }

    @PostConstruct
    public void init() {
        logger.log(Level.INFO, "SurveyController init");
        this.organisations = organisationService.findActiveOrganisations();
        this.dataSets = dataSetService.findActiveDataSets(getUserOrganisationId());
        this.columnWidthHelper = new TableColumnWidthHelper("reportsTable", loginController, userService);
        this.columnWidthHelper.load();
        loadReports();
        prepareNewReport();
    }

    public void onColumnResize(ColumnResizeEvent event) {
        columnWidthHelper.onColumnResize(event);
    }

    public void resetColumnWidths() {
        columnWidthHelper.reset();
    }

    public int getColWidth(String colKey, int defaultWidth) {
        return columnWidthHelper.getColWidth(colKey, defaultWidth);
    }

    public void loadReports() {
        reports = surveyReportService.findFiltered(
            selectedDataSetId, trancheFilter, searchQuery, highPriorityOnly, getUserOrganisationId()
        );
    }

    public void applyFilter() {
        this.first = 0;
        loadReports();
    }

    public void clearFilter() {
        this.first = 0;
        this.selectedDataSetId = null;
        this.trancheFilter = null;
        this.searchQuery = null;
        this.highPriorityOnly = false;
        loadReports();
    }

    public void prepareNewReport() {
        selectedReport = new SurveyReport();
        if (this.selectedDataSetId != null) {
            selectedReport.setDataSetId(this.selectedDataSetId);
        }
    }

    public void saveReport() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to modify survey records."));
            return;
        }

        if (selectedReport.getSurveyRef() == null || selectedReport.getSurveyRef().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Item ID is required."));
            return;
        }

        if (selectedReport.getDataSetId() == null && selectedDataSetId != null) {
            selectedReport.setDataSetId(selectedDataSetId);
        }

        Integer userOrgId = getUserOrganisationId();
        if (userOrgId != null) {
            selectedReport.setOrganisationId(userOrgId);
        }

        try {
            surveyReportService.save(selectedReport);
            loadReports();
            prepareNewReport();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Survey Report Processed cleanly."));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error saving survey report", e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save Failed", e.getMessage()));
        }
    }

    public void copyTableToClipboard() {
        if (reports == null || reports.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Nothing to Copy", "There are no survey records to copy."));
            return;
        }

        // Group records by Data Set ID while preserving display order
        java.util.Map<Integer, List<SurveyReport>> grouped = new java.util.LinkedHashMap<>();
        for (SurveyReport r : reports) {
            Integer dsKey = (r.getDataSetId() != null) ? r.getDataSetId() : -1;
            grouped.computeIfAbsent(dsKey, k -> new java.util.ArrayList<>()).add(r);
        }

        StringBuilder html = new StringBuilder();
        StringBuilder tsv = new StringBuilder();
        boolean firstGroup = true;

        for (List<SurveyReport> groupReports : grouped.values()) {
            SurveyReport first = groupReports.get(0);
            String dsName = (first.getDataSetName() != null && !first.getDataSetName().trim().isEmpty())
                ? first.getDataSetName().trim()
                : "Unspecified Data Set";
            String dsDesc = (first.getDataSetDescription() != null && !first.getDataSetDescription().trim().isEmpty())
                ? first.getDataSetDescription().trim()
                : "";

            if (!firstGroup) {
                html.append("<br/>");
                tsv.append('\n');
            }
            firstGroup = false;

            // Heading and Description Subtitle
            html.append("<h3 style=\"font-family: sans-serif; margin-bottom: 2px;\">")
                .append(escapeHtml(dsName))
                .append("</h3>");

            tsv.append(cleanTsv(dsName)).append('\n');

            if (!dsDesc.isEmpty()) {
                html.append("<p style=\"font-family: sans-serif; font-size: 9.5pt; color: #555555; font-style: italic; margin-top: 0; margin-bottom: 8px;\">")
                    .append(escapeHtml(dsDesc))
                    .append("</p>");
                tsv.append(cleanTsv(dsDesc)).append('\n');
            }

            html.append("<table border=\"1\" cellspacing=\"0\" cellpadding=\"4\" style=\"border-collapse: collapse; font-family: sans-serif; font-size: 10pt;\">")
                .append("<thead><tr style=\"background-color: #f0f0f0; font-weight: bold;\">")
                .append("<th>Item ID</th><th>Type</th><th>Element Type</th><th>Location</th>")
                .append("<th>Description</th><th>Maintenance Required</th><th>Priority</th><th>Tranche</th><th>Notes</th>")
                .append("</tr></thead><tbody>");

            tsv.append("Item ID\tType\tElement Type\tLocation\tDescription\tMaintenance Required\tPriority\tTranche\tNotes\n");

            for (SurveyReport r : groupReports) {
                String surveyRef = r.getSurveyRef() != null ? r.getSurveyRef() : "";
                String type = safeStr(r.getType());
                String elemType = safeStr(r.getElementType());
                String location = safeStr(r.getLocation());
                String desc = safeStr(r.getDescription());
                String maint = safeStr(r.getMaintenanceRequired());
                String priority = Boolean.TRUE.equals(r.getPriority()) ? "YES" : "NO";
                String tranche = safeStr(r.getTranche());
                String notes = safeStr(r.getNotes());

                html.append("<tr>")
                    .append("<td>").append(escapeHtml(surveyRef)).append("</td>")
                    .append("<td>").append(escapeHtml(type)).append("</td>")
                    .append("<td>").append(escapeHtml(elemType)).append("</td>")
                    .append("<td>").append(escapeHtml(location)).append("</td>")
                    .append("<td>").append(escapeHtml(desc)).append("</td>")
                    .append("<td>").append(escapeHtml(maint)).append("</td>")
                    .append("<td>").append(priority).append("</td>")
                    .append("<td>").append(escapeHtml(tranche)).append("</td>")
                    .append("<td>").append(escapeHtml(notes)).append("</td>")
                    .append("</tr>");

                tsv.append(cleanTsv(surveyRef)).append('\t')
                    .append(cleanTsv(type)).append('\t')
                    .append(cleanTsv(elemType)).append('\t')
                    .append(cleanTsv(location)).append('\t')
                    .append(cleanTsv(desc)).append('\t')
                    .append(cleanTsv(maint)).append('\t')
                    .append(priority).append('\t')
                    .append(cleanTsv(tranche)).append('\t')
                    .append(cleanTsv(notes)).append('\n');
            }

            html.append("</tbody></table>");
        }

        PrimeFaces.current().ajax().addCallbackParam("clipboardHtml", html.toString());
        PrimeFaces.current().ajax().addCallbackParam("clipboardText", tsv.toString());
        PrimeFaces.current().ajax().addCallbackParam("rowCount", reports.size());
    }

    private String safeStr(String s) {
        return s != null ? s : "";
    }

    private String cleanTsv(String s) {
        return s.replace("\t", " ").replace("\r", " ").replace("\n", " ");
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }
}

