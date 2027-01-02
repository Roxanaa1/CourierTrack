package com.example.couriertrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    public void sendVerificationEmail(String email, String code) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(email);
        message.setSubject("CourierTrack - Verify your email");

        message.setText("""
                Welcome to CourierTrack!

                Your verification code is: %s

                This code expires in 10 minutes.

                If you did not create an account,
                please ignore this email.

                CourierTrack Team
                """.formatted(code));

        mailSender.send(message);
    }
}