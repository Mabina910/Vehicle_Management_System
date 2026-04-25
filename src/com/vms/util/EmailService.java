package com.vms.util;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

/**
 * EmailService - Sending confirmation emails via JavaMail API
 * Covers: Unit 5.3 - Java Mail API, Sending Email
 */
public class EmailService {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String FROM_EMAIL = "mabinathapa73@gmail.com";      // <-- Change this
    private static final String FROM_PASSWORD = "oasowsagycjihvse";       // <-- Gmail App Password

    private static Session createSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.ssl.trust", SMTP_HOST);

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });
    }

    public static boolean sendBookingConfirmation(String toEmail, String passengerName,
                                                   int bookingId, String pickup,
                                                   String dropoff, String date, double fare) {
        try {
            Session session = createSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("🚗 Booking Confirmed - VMS #" + bookingId);

            String body = buildBookingEmail(passengerName, bookingId, pickup, dropoff, date, fare);
            message.setContent(body, "text/html; charset=utf-8");

            Transport.send(message);
            System.out.println("[EMAIL] Booking confirmation sent to: " + toEmail);
            return true;

        } catch (MessagingException e) {
            System.err.println("[EMAIL] Failed to send email: " + e.getMessage());
            return false;
        }
    }

    public static boolean sendDriverApprovalEmail(String toEmail, String driverName, boolean approved) {
        try {
            Session session = createSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            if (approved) {
                message.setSubject("✅ Driver Account Approved - VMS");
                String body = "<html><body style='font-family:Arial;'>" +
                    "<h2 style='color:#27ae60;'>Congratulations, " + driverName + "!</h2>" +
                    "<p>Your driver account has been <strong>approved</strong> by the admin.</p>" +
                    "<p>You can now log in and start accepting ride requests.</p>" +
                    "<p>Best regards,<br/>Vehicle Management System</p>" +
                    "</body></html>";
                message.setContent(body, "text/html; charset=utf-8");
            } else {
                message.setSubject("❌ Driver Application Rejected - VMS");
                String body = "<html><body style='font-family:Arial;'>" +
                    "<h2 style='color:#e74c3c;'>Dear " + driverName + ",</h2>" +
                    "<p>We regret to inform you that your driver application has been <strong>rejected</strong>.</p>" +
                    "<p>This may be due to invalid license or incomplete information.</p>" +
                    "<p>Please contact admin for more details.</p>" +
                    "</body></html>";
                message.setContent(body, "text/html; charset=utf-8");
            }

            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            System.err.println("[EMAIL] Failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean sendWelcomeEmail(String toEmail, String name, String role) {
        try {
            Session session = createSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Welcome to Vehicle Management System!");

            String body = "<html><body style='font-family:Arial;background:#f5f5f5;padding:20px;'>" +
                "<div style='background:#fff;border-radius:8px;padding:30px;max-width:500px;margin:auto;'>" +
                "<h1 style='color:#2c3e50;'>Welcome, " + name + "! 🚗</h1>" +
                "<p>Your <strong>" + role + "</strong> account has been created.</p>" +
                (role.equals("Driver") ?
                    "<p style='color:#e67e22;'>⏳ Your account is pending admin approval. You'll receive an email once verified.</p>" :
                    "<p style='color:#27ae60;'>✅ You can now log in and book vehicles!</p>") +
                "</div></body></html>";

            message.setContent(body, "text/html; charset=utf-8");
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            System.err.println("[EMAIL] Welcome email failed: " + e.getMessage());
            return false;
        }
    }

    private static String buildBookingEmail(String name, int bookingId, String pickup,
                                             String dropoff, String date, double fare) {
        return "<html><body style='font-family:Arial;background:#f5f5f5;padding:20px;'>" +
            "<div style='background:#fff;border-radius:10px;padding:30px;max-width:600px;margin:auto;'>" +
            "<h1 style='color:#2980b9;'>🚗 Booking Confirmed!</h1>" +
            "<p>Dear <strong>" + name + "</strong>,</p>" +
            "<p>Your booking has been confirmed. Here are the details:</p>" +
            "<table style='width:100%;border-collapse:collapse;'>" +
            "<tr><td style='padding:8px;border-bottom:1px solid #eee;'><strong>Booking ID</strong></td><td>#" + bookingId + "</td></tr>" +
            "<tr><td style='padding:8px;border-bottom:1px solid #eee;'><strong>Pickup</strong></td><td>" + pickup + "</td></tr>" +
            "<tr><td style='padding:8px;border-bottom:1px solid #eee;'><strong>Dropoff</strong></td><td>" + dropoff + "</td></tr>" +
            "<tr><td style='padding:8px;border-bottom:1px solid #eee;'><strong>Date</strong></td><td>" + date + "</td></tr>" +
            "<tr><td style='padding:8px;'><strong>Total Fare</strong></td><td style='color:#27ae60;font-size:18px;'>Rs. " + String.format("%.2f", fare) + "</td></tr>" +
            "</table>" +
            "<p style='margin-top:20px;color:#7f8c8d;'>Thank you for choosing VMS. Have a safe journey!</p>" +
            "</div></body></html>";
    }
    public static boolean sendDriverTripAssignmentEmail(String toEmail, String driverName,
            int bookingId, String passenger, String pickup, String dropoff,
            String date, String fare) {
        try {
            Session session = createSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("🚗 New Trip Assigned - Booking #" + bookingId);

            String body = "<html><body style='font-family:Arial;background:#f5f5f5;padding:20px;'>" +
                "<div style='background:#fff;border-radius:10px;padding:30px;max-width:600px;margin:auto;'>" +
                "<h1 style='color:#1e3c72;'>🚗 New Trip Assigned!</h1>" +
                "<p>Dear <strong>" + driverName + "</strong>,</p>" +
                "<p>You have been assigned a new trip. Here are the details:</p>" +
                "<table style='width:100%;border-collapse:collapse;'>" +
                "<tr><td style='padding:8px;border-bottom:1px solid #eee;background:#f8f9fa;'><strong>Booking ID</strong></td><td>#" + bookingId + "</td></tr>" +
                "<tr><td style='padding:8px;border-bottom:1px solid #eee;background:#f8f9fa;'><strong>Passenger</strong></td><td>" + passenger + "</td></tr>" +
                "<tr><td style='padding:8px;border-bottom:1px solid #eee;background:#f8f9fa;'><strong>Pickup</strong></td><td>" + pickup + "</td></tr>" +
                "<tr><td style='padding:8px;border-bottom:1px solid #eee;background:#f8f9fa;'><strong>Dropoff</strong></td><td>" + dropoff + "</td></tr>" +
                "<tr><td style='padding:8px;border-bottom:1px solid #eee;background:#f8f9fa;'><strong>Date</strong></td><td>" + date + "</td></tr>" +
                "<tr><td style='padding:8px;background:#f8f9fa;'><strong>Fare</strong></td>" +
                "<td style='color:#27ae60;font-size:18px;font-weight:bold;'>" + fare + "</td></tr>" +
                "</table>" +
                "<p style='margin-top:20px;background:#fff3cd;padding:12px;border-radius:6px;color:#856404;'>" +
                "⚠️ Please log in to the Driver Panel and accept this trip.</p>" +
                "<p style='color:#7f8c8d;'>Vehicle Management System</p>" +
                "</div></body></html>";

            message.setContent(body, "text/html; charset=utf-8");
            Transport.send(message);
            System.out.println("[EMAIL] Driver trip assignment sent to: " + toEmail);
            return true;
        } catch (MessagingException e) {
            System.err.println("[EMAIL] Driver assignment email failed: " + e.getMessage());
            return false;
        }
    }
}
