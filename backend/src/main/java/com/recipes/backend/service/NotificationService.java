package com.recipes.backend.service;

import com.recipes.backend.domain.Notification;
import com.recipes.backend.domain.NotificationTargetType;
import com.recipes.backend.dto.NotificationDTO;
import com.recipes.backend.event.NotificationCreatedEvent;
import com.recipes.backend.repository.NotificationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    private final ApplicationEventPublisher eventPublisher;

    public NotificationService(
            NotificationRepository notificationRepository,
            ApplicationEventPublisher eventPublisher) {

        this.notificationRepository = notificationRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDTO createNotification(
            String recipient,
            String message) {

        return createNotification(
                recipient,
                message,
                null,
                null
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDTO createNotification(
            String recipient,
            String message,
            NotificationTargetType targetType,
            Long targetId) {

        if (recipient == null || recipient.isBlank()) {

            throw new IllegalArgumentException(
                    "Primalac je obavezan."
            );
        }

        if (message == null || message.isBlank()
                || message.length() > 1000) {

            throw new IllegalArgumentException(
                    "Poruka mora imati od 1 do 1000 karaktera."
            );
        }

        if ((targetType == null) != (targetId == null)) {

            throw new IllegalArgumentException(
                    "Tip i identifikator sadržaja moraju biti zadati zajedno."
            );
        }

        if (targetId != null && targetId <= 0) {

            throw new IllegalArgumentException(
                    "Identifikator sadržaja mora biti pozitivan."
            );
        }

        Notification notification =
                new Notification(
                        recipient,
                        message,
                        targetType,
                        targetId
                );

        Notification savedNotification =
                notificationRepository.save(notification);

        NotificationDTO notificationDTO =
                new NotificationDTO(savedNotification);

        eventPublisher.publishEvent(
                new NotificationCreatedEvent(
                        recipient,
                        notificationDTO
                )
        );

        return notificationDTO;
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getNotifications(
            String recipient) {

        List<Notification> notifications =
                notificationRepository
                        .findByRecipientOrderByCreatedAtDescIdDesc(
                                recipient
                        );

        List<NotificationDTO> result = new ArrayList<>();

        for (Notification notification : notifications) {

            result.add(
                    new NotificationDTO(notification)
            );
        }

        return result;
    }

    @Transactional
    public NotificationDTO updateReadStatus(
            Long id,
            String recipient,
            boolean read) {

        Optional<Notification> result =
                notificationRepository.findByIdAndRecipient(
                        id,
                        recipient
                );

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