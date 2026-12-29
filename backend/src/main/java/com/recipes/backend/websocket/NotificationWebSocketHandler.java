package com.recipes.backend.websocket;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class NotificationWebSocketHandler
        extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final JwtDecoder jwtDecoder;

    private final JwtAuthenticationConverter authenticationConverter;

    private final Map<String, WebSocketSession> activeSessions =
            new ConcurrentHashMap<>();

    private final Map<String, ScheduledFuture<?>> scheduledClosures =
            new ConcurrentHashMap<>();

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public NotificationWebSocketHandler(
            JwtDecoder jwtDecoder,
            JwtAuthenticationConverter authenticationConverter) {

        this.jwtDecoder = jwtDecoder;
        this.authenticationConverter = authenticationConverter;
    }

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session) {

        scheduleClosure(session, 10000);
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message) throws IOException {

        if (activeSessions.containsKey(session.getId())) {

            closeSession(session);
            return;
        }

        String token = message.getPayload().trim();

        if (token.isBlank() || token.length() > 8192) {

            closeSession(session);
            return;
        }

        try {

            Jwt jwt = jwtDecoder.decode(token);

            AbstractAuthenticationToken authentication =
                    authenticationConverter.convert(jwt);

            if (authentication == null ||
                    !authentication.isAuthenticated()) {

                closeSession(session);
                return;
            }

            boolean allowedRole = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_USER")
                                    || authority.getAuthority().equals("ROLE_ADMIN")
                    );

            if (!allowedRole) {

                closeSession(session);
                return;
            }

            String username = authentication.getName();

            Instant expiration = jwt.getExpiresAt();

            if (username == null ||
                    username.isBlank() ||
                    expiration == null ||
                    !expiration.isAfter(Instant.now())) {

                closeSession(session);
                return;
            }

            synchronized (session) {

                if (!session.isOpen()) {
                    return;
                }

                cancelScheduledClosure(session);

                session.getAttributes().put("username", username);

                session.getAttributes().put("expiration", expiration);

                long remainingTime =
                        expiration.toEpochMilli()
                                - System.currentTimeMillis();

                if (remainingTime <= 0) {
                    closeSession(session);
                    return;
                }

                scheduleClosure(session, remainingTime);

                session.sendMessage(
                        new TextMessage(
                                "{\"type\":\"CONNECTED\"}"
                        )
                );

                activeSessions.put(session.getId(), session);
            }

        } catch (JwtException | IllegalArgumentException exception) {

            closeSession(session);
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        synchronized (session) {

            activeSessions.remove(session.getId());

            cancelScheduledClosure(session);
        }
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception) {

        closeSession(session);
    }

    private void scheduleClosure(
            WebSocketSession session,
            long delay) {

        ScheduledFuture<?> task = scheduler.schedule(
                () -> closeSession(session),
                delay,
                TimeUnit.MILLISECONDS
        );

        scheduledClosures.put(session.getId(), task);
    }

    private void cancelScheduledClosure(
            WebSocketSession session) {

        ScheduledFuture<?> task =
                scheduledClosures.remove(session.getId());

        if (task != null) {
            task.cancel(false);
        }
    }

    private void closeSession(WebSocketSession session) {

        synchronized (session) {

            activeSessions.remove(session.getId());

            cancelScheduledClosure(session);

            try {

                if (session.isOpen()) {

                    session.close(
                            CloseStatus.POLICY_VIOLATION
                    );
                }

            } catch (IOException ignored) {
                // Konekcija je već prekinuta.
            }
        }
    }

    public void sendNotification(
            String recipient,
            String notificationJson) {

        if (recipient == null || recipient.isBlank()) {
            return;
        }

        for (WebSocketSession session : activeSessions.values()) {

            synchronized (session) {

                String username = (String)
                        session.getAttributes().get("username");

                if (!recipient.equals(username)) {
                    continue;
                }

                Instant expiration = (Instant)
                        session.getAttributes().get("expiration");

                if (!session.isOpen()
                        || expiration == null
                        || !expiration.isAfter(Instant.now())) {

                    closeSession(session);
                    continue;
                }

                try {

                    session.sendMessage(
                            new TextMessage(notificationJson)
                    );

                } catch (IOException | IllegalStateException exception) {

                    logger.warn(
                            "Slanje notifikacije nije uspelo za sesiju {}.",
                            session.getId(),
                            exception
                    );

                    closeSession(session);
                }
            }
        }
    }

    @PreDestroy
    public void shutdown() {

        scheduler.shutdownNow();

        activeSessions.values().forEach(
                this::closeSession
        );

        activeSessions.clear();
        scheduledClosures.clear();
    }
}