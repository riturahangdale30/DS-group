
package com.dsgroup.dsgroup.service;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    public EmailService(
            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public void sendStudentCredentials(
            String receiverEmail,
            String studentName,
            String studentId,
            String temporaryPassword,
            String course) {

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

        if (mailSender == null || senderEmail == null
                || senderEmail.isBlank()) {
            throw new IllegalStateException(
                    "Email service is not configured."
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(receiverEmail);

        message.setSubject(
                "Welcome to D.S. Group Education - Student Account Details"
        );

        message.setText(
                "Dear " + studentName + ",\n\n" +
                "Welcome to D.S. Group Education!\n\n" +
                "Your Student Account has been successfully created.\n\n" +
                "Your Login Details:\n" +
                "Student ID: " + studentId + "\n" +
                "Temporary Password: " + temporaryPassword + "\n" +
                "Course: " + course + "\n\n" +
                "Please login to the Student Portal using these details.\n" +
                "For security reasons, you will be required to change your " +
                "temporary password during your first login.\n\n" +
                "Please keep your login credentials confidential.\n\n" +
                "Regards,\n" +
                "D.S. Group Education\n" +
                "Ambedkar Chowk, Balaghat, Madhya Pradesh\n" +
                "Email: dsgroupfoundation@gmail.com\n"
        );

        mailSender.send(message);
    }
}
