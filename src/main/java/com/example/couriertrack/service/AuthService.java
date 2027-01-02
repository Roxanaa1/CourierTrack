package com.example.couriertrack.service;

import com.example.couriertrack.dto.auth.AuthResponse;
import com.example.couriertrack.dto.auth.LoginRequest;
import com.example.couriertrack.dto.auth.RegisterRequest;
import com.example.couriertrack.dto.auth.RefreshTokenRequest;
import com.example.couriertrack.entity.RefreshToken;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ConflictException;
import com.example.couriertrack.exception.ForbiddenException;
import com.example.couriertrack.exception.UnauthorizedException;
import com.example.couriertrack.mapper.UserMapper;
import com.example.couriertrack.repository.UserRepository;
import com.example.couriertrack.security.JwtService;
import com.example.couriertrack.security.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final EmailVerificationService emailVerificationService;

    @Transactional
    public void register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "Email is already registered"
            );
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException(
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }

        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(email)
                .password(
                        passwordEncoder.encode(request.getPassword())
                )
                .emailVerified(false)
                .build();

        user = userRepository.save(user);

        emailVerificationService.generateAndSendCode(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()
                    )
            );

        } catch (AuthenticationException ex) {

            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"
                        )
                );

        ensureEmailVerified(user);

        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {

        RefreshToken oldToken =
                refreshTokenService.validateRefreshToken(
                        request.getRefreshToken()
                );

        User user = oldToken.getUser();

        ensureEmailVerified(user);

        refreshTokenService.revokeRefreshToken(oldToken);

        return generateAuthResponse(user);
    }

    @Transactional
    public void logout(
            RefreshTokenRequest request,
            Long userId
    ) {

        RefreshToken refreshToken =
                refreshTokenService.validateRefreshToken(
                        request.getRefreshToken()
                );

        if (!refreshToken.getUser().getId().equals(userId)) {
            throw new UnauthorizedException(
                    "Invalid refresh token"
            );
        }

        refreshTokenService.revokeRefreshToken(refreshToken);
    }

    private AuthResponse generateAuthResponse(User user) {

        String accessToken =
                jwtService.generateAccessToken(user);

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(userMapper.toResponse(user))
                .build();
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }
    private void ensureEmailVerified(User user) {

        if (!user.isEmailVerified()) {
            throw new ForbiddenException(
                    "Please verify your email address"
            );
        }
    }
}