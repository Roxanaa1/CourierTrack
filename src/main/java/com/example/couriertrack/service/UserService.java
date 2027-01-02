package com.example.couriertrack.service;

import com.example.couriertrack.dto.user.UpdateProfileRequest;
import com.example.couriertrack.dto.user.UserResponse;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.UserMapper;
import com.example.couriertrack.repository.UserRepository;
import com.example.couriertrack.dto.user.ChangePasswordRequest;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.repository.RefreshTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import com.example.couriertrack.dto.user.DeleteAccountRequest;
import com.example.couriertrack.repository.EmailVerificationTokenRepository;
import com.example.couriertrack.repository.UserPlatformRepository;
import com.example.couriertrack.repository.VehicleRepository;
import com.example.couriertrack.repository.WorkSessionRepository;
import com.example.couriertrack.repository.IncomeRepository;
import com.example.couriertrack.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final UserPlatformRepository userPlatformRepository;
    private final VehicleRepository vehicleRepository;
    private final WorkSessionRepository workSessionRepository;
    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    public User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
    }

    public User findUserByEmail(String email) {

        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
    }

    public UserResponse getUserById(Long id) {

        return userMapper.toResponse(findUserById(id));
    }

    public UserResponse getUserByEmail(String email) {

        return userMapper.toResponse(findUserByEmail(email));
    }

    public boolean existsByEmail(String email) {

        return userRepository.existsByEmail(
                normalizeEmail(email)
        );
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserResponse updateProfile(
            Long userId,
            UpdateProfileRequest request
    ) {

        User user = userRepository
                .findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());

        return userMapper.toResponse(
                userRepository.save(user)
        );
    }

    @Transactional
    public void changePassword(
            Long userId,
            ChangePasswordRequest request
    ) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword()
        )) {
            throw new BadRequestException(
                    "Current password is incorrect"
            );
        }

        if (request.getNewPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException(
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword()
        )) {
            throw new BadRequestException(
                    "New password must be different"
            );
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);

        var tokens = refreshTokenRepository
                .findAllByUserIdAndRevokedFalse(userId);

        tokens.forEach(token -> token.setRevoked(true));

        refreshTokenRepository.saveAll(tokens);
    }

    @Transactional
    public void deleteAccount(
            Long userId,
            DeleteAccountRequest request
    ) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            throw new BadRequestException(
                    "Password is incorrect"
            );
        }

        refreshTokenRepository.deleteAllByUserId(userId);
        refreshTokenRepository.flush();

        emailVerificationTokenRepository.deleteByUserId(userId);
        emailVerificationTokenRepository.flush();

        userPlatformRepository.deleteAllByUserId(userId);
        userPlatformRepository.flush();

        workSessionRepository.deleteAllByUserId(userId);
        workSessionRepository.flush();

        expenseRepository.deleteAllByUserId(userId);
        expenseRepository.flush();

        vehicleRepository.deleteAllByUserId(userId);
        vehicleRepository.flush();

        incomeRepository.deleteAllByUserId(userId);
        incomeRepository.flush();

        userRepository.delete(user);
    }
}