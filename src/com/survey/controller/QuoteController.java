package com.survey.controller;

import com.survey.model.Contractor;
import com.survey.model.DataSet;
import com.survey.model.Quote;
import com.survey.model.QuotePhotograph;
import com.survey.service.ContractorService;
import com.survey.service.DataSetService;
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
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.primefaces.event.ColumnResizeEvent;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.data.PageEvent;
import org.primefaces.model.file.UploadedFile;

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
    private UserService userService;

    private List<Quote> quotes;
    private List<Quote> filteredQuotes;
    private Quote selectedQuote;
    private List<Contractor> contractors;
    private List<DataSet> dataSets;
    private QuotePhotograph selectedPhoto;
    private int first = 0;
    private TableColumnWidthHelper columnWidthHelper;

    @PostConstruct
    public void init() {
        Integer orgId = getCurrentOrganisationId();
        this.contractors = contractorService.findAllContractors(orgId);
        this.dataSets = dataSetService.findAllDataSets(orgId);
        this.columnWidthHelper = new TableColumnWidthHelper("quotesTable", loginController, userService);
        this.columnWidthHelper.load();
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
            // Keep the saved quote selected in the form so photographs can be uploaded immediately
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

    public String getQuotesClipboardHtml() {
        List<Quote> source = (filteredQuotes != null) ? filteredQuotes : quotes;
        if (source == null || source.isEmpty()) {
            return "";
        }

        NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(Locale.UK);
        int maxPhotos = photographService.getClipboardMaxPhotos();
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

                List<QuotePhotograph> photos = q.getPhotographs();
                if (photos != null && !photos.isEmpty()) {
                    List<QuotePhotograph> subset = photos.subList(0, Math.min(maxPhotos, photos.size()));

                    for (QuotePhotograph photo : subset) {
                        String dataUri = photographService.buildClipboardDataUri(photo);
                        if (dataUri != null) {
                            String captionText = (photo.getCaption() != null && !photo.getCaption().isBlank())
                                ? photo.getCaption().trim()
                                : Objects.toString(photo.getOriginalFilename(), "");

                            html.append("<p style=\"margin: 8px 0 14px 0;\">")
                                .append("<img src=\"").append(dataUri).append("\" ")
                                .append("alt=\"").append(escapeHtml(captionText)).append("\" ")
                                .append("style=\"max-width: 100%; height: auto; display: block;\" />");

                            if (!captionText.isEmpty()) {
                                html.append("<br/><em>").append(escapeHtml(captionText)).append("</em>");
                            }
                            html.append("</p>\n");
                        }
                    }

                    if (photos.size() > maxPhotos) {
                        html.append("<p><em>(Showing first ")
                            .append(maxPhotos)
                            .append(" of ")
                            .append(photos.size())
                            .append(" photographs.)</em></p>\n");
                    }
                }
            }
        }
        return html.toString();
    }

    public void prepareQuotesClipboard() {
        String html = getQuotesClipboardHtml();
        org.primefaces.PrimeFaces.current().ajax().addCallbackParam("clipboardHtml", html);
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

    public void handlePhotoUpload(FileUploadEvent event) {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to upload photographs."));
            return;
        }
        if (selectedQuote == null || selectedQuote.getQuoteId() == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, "Save Quote First", "Please save the quote before uploading photographs."));
            return;
        }

        UploadedFile file = event.getFile();
        if (file == null || file.getContent() == null) {
            return;
        }

        try {
            QuotePhotograph saved = photographService.savePhotograph(
                selectedQuote.getQuoteId(),
                getCurrentOrganisationId(),
                file.getFileName(),
                file.getContentType(),
                file.getContent()
            );
            if (saved != null) {
                if (selectedQuote.getPhotographs() == null) {
                    selectedQuote.setPhotographs(new ArrayList<>());
                }
                selectedQuote.getPhotographs().add(saved);
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Uploaded", file.getFileName() + " added."));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Upload Failed", e.getMessage()));
        }
    }

    public void deletePhotograph(QuotePhotograph photo) {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to remove photographs."));
            return;
        }
        if (photo == null) {
            return;
        }
        try {
            photographService.deletePhotograph(photo);
            if (selectedQuote != null && selectedQuote.getPhotographs() != null) {
                selectedQuote.getPhotographs().remove(photo);
            }
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Removed", "Photograph removed."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Delete Failed", e.getMessage()));
        }
    }

    public void savePhotoCaption(QuotePhotograph photo) {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to edit captions."));
            return;
        }
        Integer orgId = getCurrentOrganisationId();
        if (photo == null || photo.getQuotePhotographId() == null || orgId == null) {
            return;
        }
        try {
            photographService.updateCaption(photo.getQuotePhotographId(), orgId, photo.getCaption());
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Caption Saved", "Photograph caption updated."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Caption Save Failed", e.getMessage()));
        }
    }

    public QuotePhotograph getSelectedPhoto() { return selectedPhoto; }
    public void setSelectedPhoto(QuotePhotograph selectedPhoto) { this.selectedPhoto = selectedPhoto; }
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

    public void selectPhotoById(Integer photoId) {
        this.selectedPhoto = null;
        if (photoId == null) {
            String param = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .get("photoId");
            if (param != null && !param.isBlank()) {
                try {
                    photoId = Integer.valueOf(param);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (photoId == null || this.quotes == null) {
            return;
        }
        for (Quote q : this.quotes) {
            if (q.getPhotographs() != null) {
                for (QuotePhotograph p : q.getPhotographs()) {
                    if (photoId.equals(p.getQuotePhotographId())) {
                        this.selectedPhoto = p;
                        return;
                    }
                }
            }
        }
    }

    public long getPhotoVersion(String type, String filename) {
        if (filename == null || filename.isBlank()) {
            return 0L;
        }
        try {
            java.nio.file.Path path = photographService.resolveImagePath(type, filename);
            if (path != null && java.nio.file.Files.exists(path)) {
                return java.nio.file.Files.getLastModifiedTime(path).toMillis();
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }
}

