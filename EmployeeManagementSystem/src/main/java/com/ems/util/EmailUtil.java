package com.ems.util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

/**
 * Sends email notifications using Gmail SMTP.
 */
public class EmailUtil {

    // ---- Replace with your real Gmail credentials before running ----
    private static final String FROM_EMAIL = "ems.app@gmail.com";
    private static final String APP_PASSWORD = "ems";
    // ----------------------------------------------------------------

    /**
     * Sends a plain-text email.
     * @param toEmail recipient email address
     * @param subject subject line
     * @param body email body
     */
    public static void sendEmail(String toEmail, String subject, String body) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            System.out.println("[EmailUtil] Email sent successfully to: " + toEmail);
        } catch (MessagingException e) {
            System.err.println("[EmailUtil] Failed to send email: " + e.getMessage());
        }
    }
}
