package com.recipes.backend.configuration;

import com.recipes.backend.websocket.NotificationWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfiguration implements WebSocketConfigurer {

    private final NotificationWebSocketHandler notificationHandler;

    public WebSocketConfiguration(
            NotificationWebSocketHandler notificationHandler) {

        this.notificationHandler = notificationHandler;
    }

    @Override
    public void registerWebSocketHandlers(
            WebSocketHandlerRegistry registry) {

        registry.addHandler(
                        notificationHandler,
                        "/ws/notifications"
                )
                .setAllowedOrigins("http://localhost:4200");
    }
}