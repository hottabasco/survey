package com.survey.controller;

import com.survey.model.DataSet;
import com.survey.model.Organisation;
import com.survey.service.DataSetService;
import com.survey.service.OrganisationService;
import com.survey.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import org.primefaces.event.ColumnResizeEvent;

@Named
@ViewScoped
public class DataSetController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private OrganisationService organisationService;

    @Inject
    private DataSetService dataSetService;

    @Inject
    private LoginController loginController;

    @Inject
    private UserService userService;

    private List<DataSet> dataSets;
    private DataSet selectedDataSet;
    private List<Organisation> organisations;
    private TableColumnWidthHelper columnWidthHelper;

    @PostConstruct
    public void init() {
        this.organisations = organisationService.findAllOrganisations();
        this.columnWidthHelper = new TableColumnWidthHelper("dsTable", loginController, userService);
        this.columnWidthHelper.load();
        prepareNewDataSet();
        loadDataSets();
    }

    public void loadDataSets() {
        Integer orgId = (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
        this.dataSets = dataSetService.findAllDataSets(orgId);
    }

    public void prepareNewDataSet() {
        this.selectedDataSet = new DataSet();
        this.selectedDataSet.setStartDate(LocalDate.now());
        if (loginController.getCurrentUser() != null) {
            this.selectedDataSet.setOrganisationId(loginController.getCurrentUser().getOrganisationId());
        }
    }

    public void saveDataSet() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to modify data sets."));
            return;
        }

        Integer userOrgId = (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
        if (userOrgId != null) {
            selectedDataSet.setOrganisationId(userOrgId);
        }

        try {
            dataSetService.saveDataSet(selectedDataSet);
            loadDataSets();
            prepareNewDataSet();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Data set saved successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public List<DataSet> getDataSets() { return dataSets; }
    public DataSet getSelectedDataSet() { return selectedDataSet; }
    public void setSelectedDataSet(DataSet selectedDataSet) { this.selectedDataSet = selectedDataSet; }
    public List<Organisation> getOrganisations() { return organisations; }

    public void onColumnResize(ColumnResizeEvent event) {
        columnWidthHelper.onColumnResize(event);
    }

    public void resetColumnWidths() {
        columnWidthHelper.reset();
    }

    public int getColWidth(String colKey, int defaultWidth) {
        return columnWidthHelper.getColWidth(colKey, defaultWidth);
    }
}

