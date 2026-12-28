package com.survey.controller;

import com.survey.model.Contractor;
import com.survey.model.DataSet;
import com.survey.model.Quote;
import com.survey.model.QuoteFieldPermission;
import com.survey.model.QuotePhotograph;
import com.survey.service.ContractorService;
import com.survey.service.DataSetService;
import com.survey.service.QuotePermissionService;
import com.survey.service.QuotePhotographService;
import com.survey.service.QuoteService;
import com.survey.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.primefaces.PrimeFaces;
import org.primefaces.event.ColumnResizeEvent;
import org.primefaces.event.data.PageEvent;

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

    @Inject
    private QuotePhotographService photographService;

    @Inject
    private QuotePermissionService permissionService;

    @Inject
    private UserService userService;

    private List<Quote> quotes;
    private List<Quote> filteredQuotes;
    private Quote selectedQuote;
    private List<Contractor> contractors;
    private List<DataSet> dataSets;
    private Map<String, QuoteFieldPermission> fieldPermissions;
    private int first = 0;
    private TableColumnWidthHelper columnWidthHelper;
    private final QuoteClipboardFormatter clipboardFormatter = new QuoteClipboardFormatter();

    @PostConstruct
    public void init() {
        Integer orgId = getCurrentOrganisationId();
        this.contractors = contractorService.findAllContractors(orgId);
        this.dataSets = dataSetService.findAllDataSets(orgId);
        this.columnWidthHelper = new TableColumnWidthHelper("quotesTable", loginController, userService);
        this.columnWidthHelper.load();
        loadRolePermissions();
        prepareNewQuote();
        loadQuotes();
    }

    private void loadRolePermissions() {
        if (loginController.isAdmin() || loginController.getCurrentUser() == null) {
            this.fieldPermissions = Collections.emptyMap();
            return;
        }
        this.fieldPermissions = permissionService.getPermissionMapForRole(loginController.getCurrentUser().getRole());
    }

    public boolean isTableColVisible(String fieldKey) {
        if (loginController.isAdmin()) {
            return true;
        }
        QuoteFieldPermission perm = (fieldPermissions != null) ? fieldPermissions.get(fieldKey) : null;
        return perm == null || perm.isTableVisible();
    }

    public boolean isFormFieldVisible(String fieldKey) {
        if (loginController.isAdmin()) {
            return true;
        }
        QuoteFieldPermission perm = (fieldPermissions != null) ? fieldPermissions.get(fieldKey) : null;
        return perm == null || perm.isFormVisible();
    }

    private Integer getCurrentOrganisationId() {
        return (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
    }

    public void loadQuotes() {
        this.quotes = quoteService.findAllQuotes(getCurrentOrganisationId());
        this.filteredQuotes = null;

        if (this.quotes != null && !this.quotes.isEmpty()) {
            try {
                List<Integer> quoteIds = this.quotes.stream()
                    .map(Quote::getQuoteId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

                Map<Integer, List<QuotePhotograph>> photosByQuote = photographService.findByQuoteIds(quoteIds);
                for (Quote q : this.quotes) {
                    q.setPhotographs(photosByQuote.getOrDefault(q.getQuoteId(), new ArrayList<>()));
                }
            } catch (Exception e) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", "Could not load quote photographs."));
            }
        }
    }

    public void prepareNewQuote() {
        this.first = 0;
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
            if (selectedQuote.getPhotographs() != null) {
                for (QuotePhotograph photo : selectedQuote.getPhotographs()) {
                    if (photo.getQuotePhotographId() != null) {
                        photographService.updateCaption(photo.getQuotePhotographId(), orgId, photo.getCaption());
                    }
                }
            }

            Integer savedId = selectedQuote.getQuoteId();
            loadQuotes();
            if (savedId != null && this.quotes != null) {
                this.quotes.stream()
                    .filter(q -> savedId.equals(q.getQuoteId()))
                    .findFirst()
                    .ifPresent(q -> this.selectedQuote = q);
            }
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
            if (selectedQuote.getPhotographs() != null) {
                for (QuotePhotograph photo : selectedQuote.getPhotographs()) {
                    photographService.deletePhotograph(photo);
                }
            }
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

    public void prepareQuotesClipboard() {
        List<Quote> source = (filteredQuotes != null) ? filteredQuotes : quotes;
        String html = clipboardFormatter.formatQuotesHtml(source, photographService);
        PrimeFaces.current().ajax().addCallbackParam("clipboardHtml", html);
    }

    public List<Quote> getQuotes() { return quotes; }
    public List<Quote> getFilteredQuotes() { return filteredQuotes; }
    public void setFilteredQuotes(List<Quote> filteredQuotes) { this.filteredQuotes = filteredQuotes; }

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

    public List<Contractor> getContractors() { return contractors; }
    public List<DataSet> getDataSets() { return dataSets; }
    public int getFirst() { return first; }
    public void setFirst(int first) { this.first = first; }
    public void onFilter() { this.first = 0; }
    public void onPage(PageEvent event) { this.first = event.getPage() * 10; }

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
