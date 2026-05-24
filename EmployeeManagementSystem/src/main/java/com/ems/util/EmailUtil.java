package com.ems.util;

import com.ems.model.Employee;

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
    private static final String FROM_EMAIL = "creative8240@gmail.com";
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
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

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

    /**
     * Sends a notification when an employee record is created.
     * @param employee created employee
     */
    public static void sendEmployeeCreatedEmail(Employee employee) {
        String subject = "EMS: Employee Record Created";
        String body = "Dear " + employee.getName() + ",\n\n"
                + "Your employee record has been created in the Employee Management System.\n\n"
                + "Department: " + employee.getDepartment() + "\n"
                + "Designation: " + employee.getDesignation() + "\n"
                + "Join Date: " + employee.getJoinDate() + "\n\n"
                + "Please contact the administrator if any detail is incorrect.\n\n"
                + "Regards,\nEMS Admin";

        sendEmail(employee.getEmail(), subject, body);
    }

    /**
     * Sends a notification when an employee record is updated.
     * @param employee updated employee
     */
    public static void sendEmployeeUpdatedEmail(Employee employee) {
        String subject = "EMS: Employee Record Updated";
        String body = "Dear " + employee.getName() + ",\n\n"
                + "Your employee record has been updated in the Employee Management System.\n\n"
                + "Department: " + employee.getDepartment() + "\n"
                + "Designation: " + employee.getDesignation() + "\n"
                + "Salary: INR " + employee.getSalary() + "\n"
                + "Phone: " + employee.getPhone() + "\n\n"
                + "Please contact the administrator if any detail is incorrect.\n\n"
                + "Regards,\nEMS Admin";

        sendEmail(employee.getEmail(), subject, body);
    }
}
