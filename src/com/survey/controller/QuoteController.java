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
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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
    private List<Quote> filteredQuotes;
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
        this.filteredQuotes = null;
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

    public String getQuotesClipboardHtml() {
        List<Quote> source = (filteredQuotes != null) ? filteredQuotes : quotes;
        if (source == null || source.isEmpty()) {
            return "";
        }

        NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(Locale.UK);
        StringBuilder html = new StringBuilder();

        Map<String, List<Quote>> byTitle = source.stream()
            .collect(Collectors.groupingBy(
                q -> (q.getQuoteTitle() != null && !q.getQuoteTitle().isBlank())
                    ? q.getQuoteTitle().trim()
                    : "Untitled Quote",
                LinkedHashMap::new,
                Collectors.toList()
            ));

        for (Map.Entry<String, List<Quote>> titleEntry : byTitle.entrySet()) {
            html.append("<h2>").append(escapeHtml(titleEntry.getKey())).append("</h2>\n");

            for (Quote q : titleEntry.getValue()) {
                String contractor = (q.getContractorName() != null && !q.getContractorName().isBlank())
                    ? q.getContractorName().trim()
                    : "Unknown Contractor";
                String option = (q.getQuoteOption() != null && !q.getQuoteOption().isBlank())
                    ? q.getQuoteOption().trim()
                    : "";
                String price = (q.getPrice() != null) ? currencyFmt.format(q.getPrice()) : "";

                StringBuilder secondLine = new StringBuilder();
                if (!option.isEmpty()) {
                    secondLine.append(option);
                }
                if (!price.isEmpty()) {
                    if (secondLine.length() > 0) {
                        secondLine.append(" - ");
                    }
                    secondLine.append(price);
                }

                String details = escapeHtml(Objects.toString(q.getQuoteBody(), "")).replace("\n", "<br/>");

                html.append("<h3>").append(escapeHtml(contractor));
                if (secondLine.length() > 0) {
                    html.append("<br/>").append(escapeHtml(secondLine.toString()));
                }
                html.append("</h3>\n");

                if (!details.isEmpty()) {
                    html.append("<p>").append(details).append("</p>\n");
                }
            }
        }
        return html.toString();
    }

    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }

    public List<Quote> getQuotes() {
        return quotes;
    }

    public List<Quote> getFilteredQuotes() {
        return filteredQuotes;
    }

    public void setFilteredQuotes(List<Quote> filteredQuotes) {
        this.filteredQuotes = filteredQuotes;
    }

    public Quote getSelectedQuote() {
        if (this.selectedQuote == null) {
            prepareNewQuote();
        }
        return this.selectedQuote;
    }
    
    public void setSelectedQuote(Quote selectedQuote) {
        if (selectedQuote != null) {
            this.selectedQuote = selectedQuote;
        }
    }

    public List<Contractor> getContractors() {
        return contractors;
    }

    public List<DataSet> getDataSets() {
        return dataSets;
    }
}

