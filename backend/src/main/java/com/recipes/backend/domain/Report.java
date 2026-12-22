package com.recipes.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportContentType contentType;

    @Column(nullable = false)
    private Long contentId;

    @Enumerated(EnumType.STRING)
    private PhotoType photoType;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    public void setId(Long id) {
        this.id = id;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Report() {}

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = ReportStatus.NEW;
    }

    public Long getId() {
        return id;
    }

    public String getReason() {
        return reason;
    }

    public User getReporter() {
        return reporter;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ReportStatus getStatus() {
        return status;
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

    public void setReporter(User reporter) {
        this.reporter = reporter;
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
    public void withdraw(){
        if(this.status!=ReportStatus.NEW){
            throw new IllegalStateException("Nije moguce povuci zahtev");
        }
        this.status=ReportStatus.WITHDRAWN;
    }

    public void accept() {
        if (this.status != ReportStatus.NEW) {
            throw new IllegalStateException("Prijava je vec obradjena.");
        }
        this.status = ReportStatus.ACCEPTED;
    }

    public void reject(String rejectionReason) {
        if (this.status != ReportStatus.NEW) {
            throw new IllegalStateException("Prijava je vec obradjena.");
        }

        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException("Razlog odbijanja je obavezan.");
        }

        this.rejectionReason = rejectionReason.trim();
        this.status = ReportStatus.REJECTED;
    }
}