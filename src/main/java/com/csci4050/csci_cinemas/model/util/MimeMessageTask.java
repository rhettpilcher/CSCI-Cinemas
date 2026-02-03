package com.csci4050.csci_cinemas.model.util;

import java.time.Instant;

/**
 * A MIME message task, for chron jobs
 */
public class MimeMessageTask {
    private final String[] to;
    private final String subject;
    private final String htmlBody;

    private final Instant firstAttempt;
    private Instant latestAttempt;
    private int pastAttempts = 1;
    private final int maxAttempts;

    /**
     * Creates a MIME message task with {@code message} as the message to send and the total number
     * of attempts to try sending the message in, {@code maxAttempts}.
     *
     * @param to the intended recipients of the email's email addresses
     * @param subject the subject of the email to send
     * @param htmlBody the HTML body of the email to send
     * @param maxAttempts the total number of attempts to try sending the message before giving up
     */
    public MimeMessageTask(String[] to, String subject, String htmlBody, int maxAttempts) {
        this.to = to;
        this.subject = subject;
        this.htmlBody = htmlBody;

        this.firstAttempt = Instant.now();
        this.latestAttempt = this.firstAttempt;
        this.maxAttempts = maxAttempts;
    }

    /**
     * Marks this task as having been attempted right now.
     */
    public void markAttempted() {
        this.latestAttempt = Instant.now();
        this.pastAttempts++;
    }

    public String[] getTo() {
        return to;
    }

    public String getSubject() {
        return subject;
    }

    public String getHtmlBody() {
        return htmlBody;
    }

    public Instant getFirstAttempt() {
        return firstAttempt;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public int getPastAttempts() {
        return pastAttempts;
    }

    public Instant getLatestAttempt() {
        return latestAttempt;
    }
}
