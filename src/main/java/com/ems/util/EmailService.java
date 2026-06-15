package com.ems.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailService {

    // ← Put your Gmail + App Password here
    private static final String SENDER_EMAIL = "your_gmail@gmail.com";// enter mail id
    private static final String SENDER_PASS  = "app_password_here"; //enter app password from google

    /**
     * Returns true if email sent successfully, false if it failed.
     */
    public static boolean sendEmail(String toEmail, String subject, String body) {

        Properties props = new Properties();
        props.put("mail.smtp.host",            "smtp.gmail.com");
        props.put("mail.smtp.port",            "587");
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASS);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            System.out.println("✅ Email sent to " + toEmail);
            return true;                          // ← success
        } catch (MessagingException e) {
            System.err.println("❌ Email failed: " + e.getMessage());
            return false;                         // ← failure (app still works)
        }
    }
}