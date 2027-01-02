package com.example.couriertrack.listener;

import com.example.couriertrack.event.EmailVerificationEvent;
import com.example.couriertrack.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
@RequiredArgsConstructor
public class EmailVerificationListener {

    private final EmailService emailService;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleEmailVerification(
            EmailVerificationEvent event
    ) {
        System.out.println("EMAIL EVENT RECEIVED");

        emailService.sendVerificationEmail(
                event.email(),
                event.code()
        );

        System.out.println("EMAIL SENT SUCCESSFULLY");
    }
}