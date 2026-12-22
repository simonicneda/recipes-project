package com.recipes.backend.event;
import com.recipes.backend.domain.ReportStatus;

public record ReportDecisionEvent(Long reportId, Long reporterId, ReportStatus status, String rejectionReason) {
}