package com.survey.controller;

import com.survey.model.Quote;
import com.survey.model.QuotePhotograph;
import com.survey.service.QuotePhotographService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

@Named("quotePhotoController")
@ViewScoped
public class QuotePhotoController implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private QuotePhotographService photographService;

    @Inject
    private LoginController loginController;

    @Inject
    private QuoteController quoteController;

    private QuotePhotograph selectedPhoto;

    private Integer getCurrentOrganisationId() {
        return (loginController.getCurrentUser() != null)
            ? loginController.getCurrentUser().getOrganisationId()
            : null;
    }

    public void handlePhotoUpload(FileUploadEvent event) {
        if (!loginController.isCanEdit()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Access Denied", "You do not have permission to upload photographs."));
            return;
        }
        Quote selectedQuote = quoteController.getSelectedQuote();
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
            Quote selectedQuote = quoteController.getSelectedQuote();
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
        List<Quote> quotes = quoteController.getQuotes();
        if (photoId == null || quotes == null) {
            return;
        }
        for (Quote q : quotes) {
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
            Path path = photographService.resolveImagePath(type, filename);
            if (path != null && Files.exists(path)) {
                return Files.getLastModifiedTime(path).toMillis();
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }

    public QuotePhotograph getSelectedPhoto() { return selectedPhoto; }
    public void setSelectedPhoto(QuotePhotograph selectedPhoto) { this.selectedPhoto = selectedPhoto; }
}
