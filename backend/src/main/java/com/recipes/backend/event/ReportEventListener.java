package com.recipes.backend.event;

import com.recipes.backend.domain.Report;
import com.recipes.backend.domain.Role;
import com.recipes.backend.domain.User;
import com.recipes.backend.repository.ReportRepository;
import com.recipes.backend.repository.UserRepository;
import com.recipes.backend.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import com.recipes.backend.domain.NotificationTargetType;

import java.util.List;

@Component
public class ReportEventListener {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReportEventListener(ReportRepository reportRepository, UserRepository userRepository, NotificationService notificationService) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    //notifikacija admina kada se kreira nova prijava
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReportCreated(ReportCreatedEvent event) {

        //System.out.println("LISTENER POZVAN ,ID: " + event.reportId());
        Report report = reportRepository.findById(event.reportId()).orElseThrow(() -> new RuntimeException("Prijava ne postoji."));
        List<User> admins = userRepository.findByRole(Role.ADMIN);

        String message = "Kreirana je nova prijava sa id: " + report.getId();

        for (User admin : admins) {
            notificationService.createNotification(
                    admin.getUsername(),
                    message,
                    NotificationTargetType.REPORT,
                    report.getId()
            );
        }
    }

    //notifikacija korisniku kada administrator donese odluku
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReportDecision(ReportDecisionEvent event) {

        User reporter = userRepository.findById(event.reporterId()).orElseThrow(() -> new RuntimeException("Korisnik ne postoji."));
        String message;

        if (event.status().name().equals("ACCEPTED")) {
            message = "Vasa prijava broj " + event.reportId()
                    + " je prihvacena. Prijavljeni sadrzaj je uklonjen.";
        } else {
            message = "Vasa prijava broj " + event.reportId()
                    + " je odbijena. Razlog: " + event.rejectionReason();
        }

        notificationService.createNotification(
                reporter.getUsername(),
                message,
                NotificationTargetType.REPORT,
                event.reportId()
        );
    }
}