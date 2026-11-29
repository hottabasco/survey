package com.survey.controller;

import com.survey.model.Organisation;
import com.survey.service.OrganisationService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Named("organisationController")
@ViewScoped
public class OrganisationController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private OrganisationService organisationService;

    @Inject
    private LoginController loginController;

    private List<Organisation> organisations;
    private Organisation selectedOrganisation;

    @PostConstruct
    public void init() {
        prepareNewOrganisation();
        loadOrganisations();
    }

    public void loadOrganisations() {
        this.organisations = organisationService.findAllOrganisations();
    }

    public void prepareNewOrganisation() {
        this.selectedOrganisation = new Organisation();
        this.selectedOrganisation.setStartDate(LocalDate.now());
        this.selectedOrganisation.setOrganisationActive(Boolean.TRUE);
    }

    public void saveOrganisation() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to modify organisations."));
            return;
        }
        try {
            organisationService.saveOrganisation(selectedOrganisation);
            loadOrganisations();
            prepareNewOrganisation();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Organisation saved successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void deleteOrganisation() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to delete organisations."));
            return;
        }
        if (selectedOrganisation == null || selectedOrganisation.getOrganisationId() == null) {
            return;
        }
        try {
            organisationService.deleteOrganisation(selectedOrganisation.getOrganisationId());
            loadOrganisations();
            prepareNewOrganisation();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Deleted", "Organisation removed successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Delete Failed", "Cannot delete organisation (may be referenced by other records): " + e.getMessage()));
        }
    }

    public List<Organisation> getOrganisations() {
        return organisations;
    }

    public Organisation getSelectedOrganisation() {
        return selectedOrganisation;
    }

    public void setSelectedOrganisation(Organisation selectedOrganisation) {
        this.selectedOrganisation = selectedOrganisation;
    }
}

