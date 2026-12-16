package com.recipes.backend.dto;

import com.recipes.backend.domain.Report;
import com.recipes.backend.domain.ReportContentType;
import com.recipes.backend.domain.PhotoType;

public class CreateReportDTO {

    private String reason;
    private Long reporterId;
    private ReportContentType contentType;
    private Long contentId;
    private PhotoType photoType;

    public CreateReportDTO() {}
    public CreateReportDTO(Report report){
        this.reason=report.getReason();
        this.reporterId=report.getReporter().getId();
        this.contentType=report.getContentType();
        this.contentId=report.getContentId();
        this.photoType=report.getPhotoType();
    }

    public String getReason() {
        return reason;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public ReportContentType getContentType() {
        return contentType;
    }

    public Long getContentId() {
        return contentId;
    }

    public PhotoType getPhotoType() {
        return photoType;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setReporterId(Long reporterId) {
        this.reporterId = reporterId;
    }

    public void setContentType(ReportContentType contentType) {
        this.contentType = contentType;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public void setPhotoType(PhotoType photoType) {
        this.photoType = photoType;
    }
}