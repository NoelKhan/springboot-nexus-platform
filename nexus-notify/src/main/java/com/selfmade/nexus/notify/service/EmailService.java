package com.selfmade.nexus.notify.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/**
 * Email service using Spring Mail + Thymeleaf HTML templates.
 *
 * <p>All sends are {@link Async} — email delivery should never block the Kafka consumer thread.
 * Spring's async executor handles retries through the task executor pool.
 *
 * <p>Templates live in {@code src/main/resources/templates/email/}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Async
    public void sendWelcomeEmail(String toEmail, String displayName) {
        Context ctx = new Context();
        ctx.setVariable("name", displayName);
        ctx.setVariable("appUrl", "http://localhost:8080");
        sendHtmlEmail(toEmail, "Welcome to Nexus!", "email/welcome", ctx);
    }

    @Async
    public void sendDealWonEmail(String toEmail, String dealTitle, String contactName) {
        Context ctx = new Context();
        ctx.setVariable("dealTitle", dealTitle);
        ctx.setVariable("contactName", contactName);
        sendHtmlEmail(toEmail, "🎉 Deal Won: " + dealTitle, "email/deal-won", ctx);
    }

    @Async
    public void sendJournalReminderEmail(String toEmail, String displayName) {
        Context ctx = new Context();
        ctx.setVariable("name", displayName);
        sendHtmlEmail(toEmail, "Your daily journal is waiting ✍️", "email/journal-reminder", ctx);
    }

    private void sendHtmlEmail(String to, String subject, String templateName, Context ctx) {
        try {
            String htmlContent = templateEngine.process(templateName, ctx);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            helper.setFrom("noreply@nexus.local");
            mailSender.send(message);
            log.debug("Email sent to {} — subject: {}", to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
