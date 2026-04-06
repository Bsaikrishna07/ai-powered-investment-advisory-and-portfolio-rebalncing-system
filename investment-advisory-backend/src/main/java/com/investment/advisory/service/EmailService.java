package com.investment.advisory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendResetPasswordEmail(String toEmail, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("StockS AI <no-reply@stocksai.com>");
        message.setTo(toEmail);
        message.setSubject("Password Reset Request - StockS AI");
        message.setText("Dear " + name + ",\n\n" +
                "We received a request to reset your password for your StockS AI account.\n\n" +
                "Since this is a project demonstration, your password has been reset to: StockS@123\n\n" +
                "Please login and change your password immediately.\n\n" +
                "Best regards,\n" +
                "The StockS AI Team");
        
        mailSender.send(message);
    }
}
