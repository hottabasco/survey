package com.survey.controller;

import com.survey.model.Contractor;
import com.survey.model.DataSet;
import com.survey.model.Quote;
import com.survey.service.DatabaseService;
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
    private DatabaseService dbService;

    @Inject
    private LoginController loginController;

    private List<Quote> quotes;
    private Quote selectedQuote;
    private List<Contractor> contractors;
    private List<DataSet> dataSets;

    @PostConstruct
    public void init() {
        this.contractors = dbService.findAllContractors();
        this.dataSets = dbService.findAllDataSets();
        prepareNewQuote();
        loadQuotes();
    }

    public void loadQuotes() {
        this.quotes = dbService.findAllQuotes();
    }

    public void prepareNewQuote() {
        this.selectedQuote = new Quote();
        this.selectedQuote.setQuoteDate(LocalDate.now());
        this.selectedQuote.setQuoteActive(Boolean.TRUE);
        this.selectedQuote.setQuoteAccepted(Boolean.FALSE);
    }

    public void saveQuote() {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to modify quotes."));
            return;
        }
        try {
            dbService.saveQuote(selectedQuote);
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
        if (selectedQuote == null || selectedQuote.getQuoteId() == null) {
            return;
        }
        try {
            dbService.deleteQuote(selectedQuote.getQuoteId());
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

