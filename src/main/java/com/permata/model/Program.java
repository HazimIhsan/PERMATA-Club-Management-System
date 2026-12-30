package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing a PERMATA club program / event (UC-02 & UC-03).
 */
public class Program implements Serializable {
    private static final long serialVersionUID = 1L;

    private String programId;
    private String title;
    private int editionYear;
    private String date;
    private String time;
    private String venue;
    private String objectives;
    private double budgetRm;
    private int capacity;
    private int registeredCount;
    private boolean repeatingAnnual;
    private String priorProgramGroupId;
    private String programGroupId;
    private String approvalStatus;
    private String advisorFeedback;
    private boolean registrationOpen;
    private String createdBy;
    private String createdById;
    private String reviewedById;
    private String reviewedAt;

    public Program() {
    }

    public Program(String programId, String title, int editionYear, String date, String time,
                   String venue, String objectives, double budgetRm, int capacity,
                   int registeredCount, boolean repeatingAnnual, String priorProgramGroupId,
                   String programGroupId, String approvalStatus, String advisorFeedback,
                   boolean registrationOpen, String createdBy) {
        this.programId = programId;
        this.title = title;
        this.editionYear = editionYear;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.objectives = objectives;
        this.budgetRm = budgetRm;
        this.capacity = capacity;
        this.registeredCount = registeredCount;
        this.repeatingAnnual = repeatingAnnual;
        this.priorProgramGroupId = priorProgramGroupId;
        this.programGroupId = programGroupId;
        this.approvalStatus = approvalStatus;
        this.advisorFeedback = advisorFeedback;
        this.registrationOpen = registrationOpen;
        this.createdBy = createdBy;
    }

    public int getAvailableSlots() {
        return Math.max(0, capacity - registeredCount);
    }

    public boolean isFull() {
        return getAvailableSlots() <= 0;
    }

    public boolean isOpenForRegistration() {
        return "Approved".equalsIgnoreCase(approvalStatus) && registrationOpen;
    }

    public String getFormattedBudget() {
        return String.format("%.2f", budgetRm);
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getEditionYear() {
        return editionYear;
    }

    public void setEditionYear(int editionYear) {
        this.editionYear = editionYear;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getObjectives() {
        return objectives;
    }

    public void setObjectives(String objectives) {
        this.objectives = objectives;
    }

    public double getBudgetRm() {
        return budgetRm;
    }

    public void setBudgetRm(double budgetRm) {
        this.budgetRm = budgetRm;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(int registeredCount) {
        this.registeredCount = registeredCount;
    }

    public boolean isRepeatingAnnual() {
        return repeatingAnnual;
    }

    public void setRepeatingAnnual(boolean repeatingAnnual) {
        this.repeatingAnnual = repeatingAnnual;
    }

    public String getPriorProgramGroupId() {
        return priorProgramGroupId;
    }

    public void setPriorProgramGroupId(String priorProgramGroupId) {
        this.priorProgramGroupId = priorProgramGroupId;
    }

    public String getProgramGroupId() {
        return programGroupId;
    }

    public void setProgramGroupId(String programGroupId) {
        this.programGroupId = programGroupId;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getAdvisorFeedback() {
        return advisorFeedback;
    }

    public void setAdvisorFeedback(String advisorFeedback) {
        this.advisorFeedback = advisorFeedback;
    }

    public boolean isRegistrationOpen() {
        return registrationOpen;
    }

    public void setRegistrationOpen(boolean registrationOpen) {
        this.registrationOpen = registrationOpen;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedById() {
        return createdById;
    }

    public void setCreatedById(String createdById) {
        this.createdById = createdById;
    }

    public String getReviewedById() {
        return reviewedById;
    }

    public void setReviewedById(String reviewedById) {
        this.reviewedById = reviewedById;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(String reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
