package com.recipes.backend.dto;

import com.recipes.backend.domain.Notification;
import com.recipes.backend.domain.NotificationTargetType;

import java.time.LocalDateTime;

public class NotificationDTO {

    private Long id;

    private String message;

    private LocalDateTime createdAt;

    private boolean read;

    private NotificationTargetType targetType;

    private Long targetId;

    public NotificationDTO() {
    }

    public NotificationDTO(Notification notification) {

        this.id = notification.getId();
        this.message = notification.getMessage();
        this.createdAt = notification.getCreatedAt();
        this.read = notification.isRead();
        this.targetType = notification.getTargetType();
        this.targetId = notification.getTargetId();
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public NotificationTargetType getTargetType() {
        return targetType;
    }

    public Long getTargetId() {
        return targetId;
    }
}