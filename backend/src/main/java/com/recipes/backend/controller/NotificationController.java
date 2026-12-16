package com.recipes.backend.controller;

import com.recipes.backend.dto.NotificationDTO;
import com.recipes.backend.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getNotifications(
            Principal principal) {

        String recipient = principal.getName();

        List<NotificationDTO> notifications =
                notificationService.getNotifications(recipient);

        return ResponseEntity.ok(notifications);
    }

    @PatchMapping("/{id}/read-status")
    public ResponseEntity<NotificationDTO> updateReadStatus(
            @PathVariable("id") Long id,
            @RequestParam("read") boolean read,
            Principal principal) {

        String recipient = principal.getName();

        NotificationDTO notification =
                notificationService.updateReadStatus(
                        id, recipient, read);

        if (notification == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(notification);
    }
}