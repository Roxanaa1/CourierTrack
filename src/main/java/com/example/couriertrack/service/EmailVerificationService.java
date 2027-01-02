package com.example.couriertrack.service;

import com.example.couriertrack.entity.EmailVerificationToken;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.event.EmailVerificationEvent;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.repository.EmailVerificationTokenRepository;
import com.example.couriertrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int CODE_EXPIRATION_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;

    @Transactional
    public void generateAndSendCode(User user) {

        User lockedUser = userRepository
                .findByIdForUpdate(user.getId())
                .orElseThrow(() ->
                        new BadRequestException("User not found")
                );

        if (lockedUser.isEmailVerified()) {
            throw new BadRequestException(
                    "Email is already verified"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        EmailVerificationToken token = tokenRepository
                .findByUserId(lockedUser.getId())
                .orElse(null);

        if (token != null &&
                token.getCreatedAt()
                        .plusSeconds(RESEND_COOLDOWN_SECONDS)
                        .isAfter(now)) {

            throw new BadRequestException(
                    "Please wait before requesting another code"
            );
        }

        String code = String.format(
                Locale.ROOT,
                "%06d",
                RANDOM.nextInt(1_000_000)
        );

        if (token == null) {
            token = new EmailVerificationToken();
            token.setUser(lockedUser);
        }

        token.setCodeHash(passwordEncoder.encode(code));
        token.setCreatedAt(now);
        token.setExpiresAt(
                now.plusMinutes(CODE_EXPIRATION_MINUTES)
        );
        token.setAttempts(0);
        token.setUsed(false);

        tokenRepository.save(token);

        eventPublisher.publishEvent(
                new EmailVerificationEvent(
                        lockedUser.getEmail(),
                        code
                )
        );
    }

    @Transactional(
            noRollbackFor = BadRequestException.class
    )
    public void verifyEmail(String email, String code) {

        User user = findUserForUpdate(email);

        if (user.isEmailVerified()) {
            throw new BadRequestException(
                    "Email is already verified"
            );
        }

        EmailVerificationToken token = tokenRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Verification code not found"
                        )
                );

        if (token.isUsed()) {
            throw new BadRequestException(
                    "Verification code already used"
            );
        }

        if (!token.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            throw new BadRequestException(
                    "Verification code has expired"
            );
        }

        if (token.getAttempts() >= MAX_ATTEMPTS) {
            throw new BadRequestException(
                    "Maximum verification attempts exceeded"
            );
        }

        if (!passwordEncoder.matches(
                code,
                token.getCodeHash()
        )) {

            token.setAttempts(token.getAttempts() + 1);

            tokenRepository.save(token);

            throw new BadRequestException(
                    "Invalid verification code"
            );
        }

        token.setUsed(true);
        user.setEmailVerified(true);

        tokenRepository.save(token);
        userRepository.save(user);
    }

    @Transactional
    public void resendCode(String email) {

        User user = findUserForUpdate(email);

        generateAndSendCode(user);
    }

    private User findUserForUpdate(String email) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new BadRequestException("User not found")
                );

        return userRepository
                .findByIdForUpdate(user.getId())
                .orElseThrow(() ->
                        new BadRequestException("User not found")
                );
    }
}