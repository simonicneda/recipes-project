package com.recipes.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String from;
    private final String frontendUrl;

    public EmailService(JavaMailSender mailSender,
                        @Value("${mail.from}") String from,
                        @Value("${frontend-url}") String frontendUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.frontendUrl = frontendUrl;
    }

    public void sendActivationEmail(String to, String username, String token) {
        String link = frontendUrl + "/activate?token=" + token;
        send(to, "Aktivacija naloga",
                "Zdravo " + username + ",\n\n"
                        + "hvala na registraciji. Nalog aktiviraš klikom na link:\n"
                        + link + "\n\n"
                        + "Link važi 24 sata.");
    }
    public void sendPasswordResetEmail(String to, String username, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        send(to, "Resetovanje lozinke",
                "Zdravo " + username + ",\n\n"
                        + "zatražena je nova lozinka za tvoj nalog. Novu lozinku postavljaš klikom na link:\n"
                        + link + "\n\n"
                        + "Link važi 1 sat i može se iskoristiti samo jednom.\n"
                        + "Ako nisi ti tražila promenu, samo zanemari ovaj mejl.");
    }

    private void send(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}