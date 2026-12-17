package com.survey.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

public class Quote implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer quoteId;
    private Integer contractorId;
    private String contractorName;
    private String quoteTitle;
    private LocalDate quoteDate;
    private String quoteOption;
    private String quoteBody;
    private Integer dataSetId;
    private String dataSetName;
    private String tranche;
    private Boolean quoteActive;
    private Boolean quoteAccepted;
    private BigDecimal price;
    private Integer organisationId;
    private String organisationName; // Optional: useful if joining with organisation table
    private List<QuotePhotograph> photographs = new ArrayList<>();

    public Integer getQuoteId() {
        return quoteId;
    }

    public void setQuoteId(Integer quoteId) {
        this.quoteId = quoteId;
    }

    public Integer getContractorId() {
        return contractorId;
    }

    public void setContractorId(Integer contractorId) {
        this.contractorId = contractorId;
    }

    public String getContractorName() {
        return contractorName;
    }

    public void setContractorName(String contractorName) {
        this.contractorName = contractorName;
    }

    public String getQuoteTitle() {
        return quoteTitle;
    }

    public void setQuoteTitle(String quoteTitle) {
        this.quoteTitle = quoteTitle;
    }

    public LocalDate getQuoteDate() {
        return quoteDate;
    }

    public void setQuoteDate(LocalDate quoteDate) {
        this.quoteDate = quoteDate;
    }

    public String getQuoteOption() {
        return quoteOption;
    }

    public void setQuoteOption(String quoteOption) {
        this.quoteOption = quoteOption;
    }

    public String getQuoteBody() {
        return quoteBody;
    }

    public void setQuoteBody(String quoteBody) {
        this.quoteBody = quoteBody;
    }

    public Integer getDataSetId() {
        return dataSetId;
    }

    public void setDataSetId(Integer dataSetId) {
        this.dataSetId = dataSetId;
    }

    public String getDataSetName() {
        return dataSetName;
    }

    public void setDataSetName(String dataSetName) {
        this.dataSetName = dataSetName;
    }

    public String getTranche() {
        return tranche;
    }

    public void setTranche(String tranche) {
        this.tranche = tranche;
    }

    public Boolean getQuoteActive() {
        return quoteActive;
    }

    public void setQuoteActive(Boolean quoteActive) {
        this.quoteActive = quoteActive;
    }

    public Boolean getQuoteAccepted() {
        return quoteAccepted;
    }

    public void setQuoteAccepted(Boolean quoteAccepted) {
        this.quoteAccepted = quoteAccepted;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getOrganisationId() {
        return organisationId;
    }
    
    public void setOrganisationId(Integer organisationId) {
        this.organisationId = organisationId;
    }
    
    public String getOrganisationName() {
        return organisationName;
    }
    
    public void setOrganisationName(String organisationName) {
        this.organisationName = organisationName;
    }

    public List<QuotePhotograph> getPhotographs() {
        return photographs;
    }
    
    public void setPhotographs(List<QuotePhotograph> photographs) {
        this.photographs = photographs;
    }
}

