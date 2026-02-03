package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.util.MimeMessageTask;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.LinkedList;
import java.util.Queue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Handles the sending of emails
 */
@Service
public class EmailService {
    private final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private Queue<MimeMessageTask> pendingRetries = new LinkedList<>();

    // Injections
    private final JavaMailSender mailSender;

    /**
     * Injection-ready {@code EmailService} constructor.
     */
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends an HTML-bodied email with the provided subject and body to the desired recipients.
     *
     * @param to the intended recipients of the email's email addresses
     * @param subject the subject of the email to send
     * @param htmlBody the HTML body of the email to send
     *
     * @throws MessagingException if a message could not be created
     * @return {@code true} if the message successfully sent this time, {@code false} otherwise
     */
    public boolean sendHtmlEmail(String[] to, String subject, String htmlBody) {
        String recipients = "";
        if (to.length <= 5) {
            String.join(", ", to);
        } else {
            recipients = to.length + " recipients";
        }

        MimeMessageTask messageTask = null;
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                mimeMessage, true, "UTF-8");
            helper.setTo("csci.cinemas@gmail.com"); // So we have at least one normal recipient
            helper.setBcc(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            messageTask = new MimeMessageTask(to, subject, htmlBody, 3);
            messageTask.markAttempted();
            mailSender.send(mimeMessage);
            logger.debug("Sent HTML email with subject {} to {}", subject, recipients);
            return true;
        } catch (MessagingException | MailException e) {
            if (messageTask != null) {
                if (messageTask.getPastAttempts() < messageTask.getMaxAttempts()) {
                    logger.warn("Failed to send email. Queuing for retry.");
                    pendingRetries.add(messageTask);
                } else {
                    logger.warn("Failed to send email after {} attempts.",
                        messageTask.getMaxAttempts());
                }
                logger.error("Failed to send HTML email with subject {} to {}", subject,
                    recipients);
            }
            return false;
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void retryEmailSend() {
        logger.trace("Starting batch of email retries...");
        if (pendingRetries.isEmpty()) {
            logger.trace("No emails queued for retry. Batch complete.");
        } else {
            int successes = 0;
            for (MimeMessageTask pendingEmail : pendingRetries) {
                boolean retrySuccessful = sendHtmlEmail(pendingEmail.getTo(),
                    pendingEmail.getSubject(), pendingEmail.getHtmlBody());

                if (retrySuccessful) {
                    successes++;
                }
            }
            logger.trace("Email retry batch completed with {} successful sends", successes);
        }
    }
}
