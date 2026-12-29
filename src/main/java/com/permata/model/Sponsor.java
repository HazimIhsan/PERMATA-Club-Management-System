package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing an external sponsor or partner in the PERMATA CRM directory (UC-05).
 */
public class Sponsor implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sponsorId;
    private String companyName;
    private String industry;
    private String tier;
    private String contactPerson;
    private String contactEmail;
    private String contactPhone;
    private double contributionRm;
    private String contributionNotes;
    private String status;
    private String linkedProgram;
    private String lastContacted;

    public Sponsor() {
    }

    public Sponsor(String sponsorId, String companyName, String industry, String tier,
                   String contactPerson, String contactEmail, String contactPhone,
                   double contributionRm, String contributionNotes, String status,
                   String linkedProgram, String lastContacted) {
        this.sponsorId = sponsorId;
        this.companyName = companyName;
        this.industry = industry;
        this.tier = tier;
        this.contactPerson = contactPerson;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.contributionRm = contributionRm;
        this.contributionNotes = contributionNotes;
        this.status = status;
        this.linkedProgram = linkedProgram;
        this.lastContacted = lastContacted;
    }

    public String getSponsorId() {
        return sponsorId;
    }

    public void setSponsorId(String sponsorId) {
        this.sponsorId = sponsorId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public double getContributionRm() {
        return contributionRm;
    }

    public void setContributionRm(double contributionRm) {
        this.contributionRm = contributionRm;
    }

    public String getContributionNotes() {
        return contributionNotes;
    }

    public void setContributionNotes(String contributionNotes) {
        this.contributionNotes = contributionNotes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLinkedProgram() {
        return linkedProgram;
    }

    public void setLinkedProgram(String linkedProgram) {
        this.linkedProgram = linkedProgram;
    }

    public String getLastContacted() {
        return lastContacted;
    }

    public void setLastContacted(String lastContacted) {
        this.lastContacted = lastContacted;
    }
}
