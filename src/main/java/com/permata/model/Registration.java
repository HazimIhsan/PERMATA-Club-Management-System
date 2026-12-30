package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing a member's registration for a PERMATA program (UC-03).
 */
public class Registration implements Serializable {
    private static final long serialVersionUID = 1L;

    private String registrationId;
    private String programId;
    private String programTitle;
    private String eventDate;
    private String venue;
    private String userId;
    private String userName;
    private String registeredAt;
    private String status;

    public Registration() {
    }

    public Registration(String registrationId, String programId, String programTitle,
                        String userId, String userName, String registeredAt, String status) {
        this.registrationId = registrationId;
        this.programId = programId;
        this.programTitle = programTitle;
        this.userId = userId;
        this.userName = userName;
        this.registeredAt = registeredAt;
        this.status = status;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public String getProgramTitle() {
        return programTitle;
    }

    public void setProgramTitle(String programTitle) {
        this.programTitle = programTitle;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(String registeredAt) {
        this.registeredAt = registeredAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
