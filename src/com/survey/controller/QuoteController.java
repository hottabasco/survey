package com.survey.controller;

import com.survey.model.Contractor;
import com.survey.model.DataSet;
import com.survey.model.Quote;
import com.survey.service.QuoteService;
import com.survey.service.ContractorService;
import com.survey.service.DataSetService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Named("quoteController")
@ViewScoped
public class QuoteController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private QuoteService quoteService;

    @Inject
    private ContractorService contractorService;

    @Inject
    private DataSetService dataSetService;

    @Inject
    private LoginController loginController;

    private List<Quote> quotes;
    private Quote selectedQuote;
    private List<Contractor> contractors;
    private List<DataSet> dataSets;

    @PostConstruct
    public void init() {
        Integer orgId = getCurrentOrganisationId();
        this.contractors = contractorService.findAllContractors(orgId);
        this.dataSets = dataSetService.findAllDataSets(orgId);
        prepareNewQuote();
        loadQuotes();
    }

    private Integer getCurrentOrganisationId() {
        return (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
    }

    public void loadQuotes() {
        this.quotes = quoteService.findAllQuotes(getCurrentOrganisationId());
    }

    public void prepareNewQuote() {
        this.selectedQuote = new Quote();
        this.selectedQuote.setQuoteDate(LocalDate.now());
        this.selectedQuote.setQuoteActive(Boolean.TRUE);
        this.selectedQuote.setQuoteAccepted(Boolean.FALSE);
        this.selectedQuote.setOrganisationId(getCurrentOrganisationId());
    }

    public void saveQuote() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to modify quotes."));
            return;
        }
        Integer orgId = getCurrentOrganisationId();
        if (orgId == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No active organisation found for the current user."));
            return;
        }
        try {
            selectedQuote.setOrganisationId(orgId);
            quoteService.saveQuote(selectedQuote);
            loadQuotes();
            prepareNewQuote();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Quote saved successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void deleteQuote() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to delete quotes."));
            return;
        }
        Integer orgId = getCurrentOrganisationId();
        if (selectedQuote == null || selectedQuote.getQuoteId() == null || orgId == null) {
            return;
        }
        try {
            quoteService.deleteQuote(selectedQuote.getQuoteId(), orgId);
            loadQuotes();
            prepareNewQuote();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Deleted", "Quote removed successfully."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Delete Failed", e.getMessage()));
        }
    }

    public List<Quote> getQuotes() {
        return quotes;
    }

    public Quote getSelectedQuote() {
        return selectedQuote;
    }

    public void setSelectedQuote(Quote selectedQuote) {
        this.selectedQuote = selectedQuote;
    }

    public List<Contractor> getContractors() {
        return contractors;
    }

    public List<DataSet> getDataSets() {
        return dataSets;
    }
}

