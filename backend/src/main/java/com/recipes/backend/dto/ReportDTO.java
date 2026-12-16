package com.recipes.backend.dto;

import com.recipes.backend.domain.PhotoType;
import com.recipes.backend.domain.Report;
import com.recipes.backend.domain.ReportContentType;
import com.recipes.backend.domain.ReportStatus;

import java.time.LocalDateTime;

public class ReportDTO {

    private Long id;
    private String reason;
    private LocalDateTime createdAt;
    private ReportStatus status;
    private ReportContentType contentType;
    private Long contentId;
    private PhotoType photoType;

    public ReportDTO(Report report) {
        this.id = report.getId();
        this.reason = report.getReason();
        this.createdAt = report.getCreatedAt();
        this.status = report.getStatus();
        this.contentType = report.getContentType();
        this.contentId = report.getContentId();
        this.photoType = report.getPhotoType();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public ReportContentType getContentType() {
        return contentType;
    }

    public void setContentType(ReportContentType contentType) {
        this.contentType = contentType;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public PhotoType getPhotoType() {
        return photoType;
    }

    public void setPhotoType(PhotoType photoType) {
        this.photoType = photoType;
    }
}