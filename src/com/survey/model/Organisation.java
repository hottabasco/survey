package com.survey.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Organisation implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer organisationId;
    private String organisationName;
    private String organisationCode;
    private String address;
    private LocalDate startDate;
    private Boolean organisationActive;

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

    public String getOrganisationCode() {
        return organisationCode;
    }

    public void setOrganisationCode(String organisationCode) {
        this.organisationCode = organisationCode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Boolean getOrganisationActive() {
        return organisationActive;
    }

    public void setOrganisationActive(Boolean organisationActive) {
        this.organisationActive = organisationActive;
    }
}

