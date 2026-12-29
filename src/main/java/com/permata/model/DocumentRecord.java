package com.permata.model;

import java.io.Serializable;

/**
 * Plain JavaBean representing an archived club document or program proposal (UC-04).
 */
public class DocumentRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String docId;
    private String title;
    private String docType;
    private int year;
    private String programTitle;
    private String fileName;
    private String fileSize;
    private String uploadedBy;
    private String uploadedDate;
    private String reviewStatus;
    private String summaryNotes;

    public DocumentRecord() {
    }

    public DocumentRecord(String docId, String title, String docType, int year,
                          String programTitle, String fileName, String fileSize,
                          String uploadedBy, String uploadedDate, String reviewStatus,
                          String summaryNotes) {
        this.docId = docId;
        this.title = title;
        this.docType = docType;
        this.year = year;
        this.programTitle = programTitle;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.uploadedBy = uploadedBy;
        this.uploadedDate = uploadedDate;
        this.reviewStatus = reviewStatus;
        this.summaryNotes = summaryNotes;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDocType() {
        return docType;
    }

    public void setDocType(String docType) {
        this.docType = docType;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getProgramTitle() {
        return programTitle;
    }

    public void setProgramTitle(String programTitle) {
        this.programTitle = programTitle;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public String getUploadedDate() {
        return uploadedDate;
    }

    public void setUploadedDate(String uploadedDate) {
        this.uploadedDate = uploadedDate;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getSummaryNotes() {
        return summaryNotes;
    }

    public void setSummaryNotes(String summaryNotes) {
        this.summaryNotes = summaryNotes;
    }
}
