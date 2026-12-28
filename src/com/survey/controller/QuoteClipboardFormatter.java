package com.survey.controller;

import com.survey.model.Quote;
import com.survey.model.QuotePhotograph;
import com.survey.service.QuotePhotographService;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class QuoteClipboardFormatter implements Serializable {
    private static final long serialVersionUID = 1L;

    public String formatQuotesHtml(List<Quote> source, QuotePhotographService photographService) {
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

    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }
}
