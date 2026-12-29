package com.recipes.backend.event;

import com.recipes.backend.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
public class NotificationEventListener {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    NotificationEventListener.class
            );

    private final NotificationWebSocketHandler webSocketHandler;

    private final ObjectMapper objectMapper;

    public NotificationEventListener(
            NotificationWebSocketHandler webSocketHandler,
            ObjectMapper objectMapper) {

        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleNotificationCreated(
            NotificationCreatedEvent event) {

        try {

            Map<String, Object> payload = Map.of(
                    "type", "NOTIFICATION",
                    "notification", event.notification()
            );

            String notificationJson =
                    objectMapper.writeValueAsString(payload);

            webSocketHandler.sendNotification(
                    event.recipient(),
                    notificationJson
            );

        } catch (RuntimeException exception) {

            logger.error(
                    "Greška prilikom slanja notifikacije {}.",
                    event.notification().getId(),
                    exception
            );
        }
    }
}