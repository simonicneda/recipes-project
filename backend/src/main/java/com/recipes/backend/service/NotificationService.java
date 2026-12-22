package com.recipes.backend.service;

import com.recipes.backend.domain.Notification;
import com.recipes.backend.dto.NotificationDTO;
import com.recipes.backend.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDTO createNotification(
            String recipient, String message) {

        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException(
                    "Primalac je obavezan.");
        }

        if (message == null || message.isBlank()
                || message.length() > 1000) {
            throw new IllegalArgumentException(
                    "Poruka mora imati od 1 do 1000 karaktera.");
        }

        Notification notification =
                new Notification(recipient, message);

        Notification savedNotification =
                notificationRepository.save(notification);

        return new NotificationDTO(savedNotification);
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotifications(
            String recipient) {

        List<Notification> notifications =
                notificationRepository
                        .findByRecipientOrderByCreatedAtDescIdDesc(recipient);

        List<NotificationDTO> result = new ArrayList<>();

        for (Notification notification : notifications) {
            result.add(new NotificationDTO(notification));
        }

        return result;
    }

    @Transactional
    public NotificationDTO updateReadStatus(
            Long id, String recipient, boolean read) {

        Optional<Notification> result =
                notificationRepository.findByIdAndRecipient(
                        id, recipient);

        if (result.isEmpty()) {
            return null;
        }

        Notification notification = result.get();

        notification.setRead(read);

        Notification savedNotification =
                notificationRepository.save(notification);

        return new NotificationDTO(savedNotification);
    }
}