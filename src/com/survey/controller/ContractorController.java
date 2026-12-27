package com.survey.controller;

import com.survey.model.Contractor;
import com.survey.service.ContractorService;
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
import org.primefaces.event.data.PageEvent;

@Named
@ViewScoped
public class ContractorController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private ContractorService contractorService;

    @Inject
    private LoginController loginController;

    @Inject
    private UserService userService;

    private List<Contractor> contractors;
    private Contractor selectedContractor;
    private int first = 0;
    private TableColumnWidthHelper columnWidthHelper;

    @PostConstruct
    public void init() {
        this.columnWidthHelper = new TableColumnWidthHelper("contractorsTable", loginController, userService);
        this.columnWidthHelper.load();
        prepareNewContractor();
        loadContractors();
    }

    private Integer getCurrentOrganisationId() {
        return (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
    }

    public void loadContractors() {
        this.contractors = contractorService.findAllContractors(getCurrentOrganisationId());
    }

    public void prepareNewContractor() {
        this.selectedContractor = new Contractor();
        this.selectedContractor.setStartDate(LocalDate.now());
        this.selectedContractor.setOrganisationId(getCurrentOrganisationId());
    }

    public void saveContractor() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to modify contractors."));
            return;
        }
        Integer orgId = getCurrentOrganisationId();
        if (orgId == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No active organisation found for the current user."));
            return;
        }
        try {
            selectedContractor.setOrganisationId(orgId);
            contractorService.saveContractor(selectedContractor);
            loadContractors();
            prepareNewContractor();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Contractor saved successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void deleteContractor() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to delete contractors."));
            return;
        }
        Integer orgId = getCurrentOrganisationId();
        if (selectedContractor == null || selectedContractor.getContractorId() == null || orgId == null) {
            return;
        }
        try {
            contractorService.deleteContractor(selectedContractor.getContractorId(), orgId);
            loadContractors();
            prepareNewContractor();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Deleted", "Contractor removed successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Delete Failed", "Cannot delete contractor (may be referenced by other records): " + e.getMessage()));
        }
    }

    public List<Contractor> getContractors() {
        return contractors;
    }

    public Contractor getSelectedContractor() {
        return selectedContractor;
    }

    public void setSelectedContractor(Contractor selectedContractor) {
        this.selectedContractor = selectedContractor;
    }

    public int getFirst() {
        return first;
    }

    public void setFirst(int first) {
        this.first = first;
    }

    public void onPage(PageEvent event) {
        this.first = event.getPage() * 10;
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
}

