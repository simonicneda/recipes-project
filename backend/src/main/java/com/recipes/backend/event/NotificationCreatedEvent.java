package com.recipes.backend.event;

import com.recipes.backend.dto.NotificationDTO;

public record NotificationCreatedEvent(
        String recipient,
        NotificationDTO notification
) {
}