package com.example.couriertrack.controller;

import com.example.couriertrack.dto.user.UserResponse;
import com.example.couriertrack.dto.user.UpdateProfileRequest;
import com.example.couriertrack.service.UserService;
import com.example.couriertrack.dto.user.ChangePasswordRequest;
import com.example.couriertrack.dto.user.DeleteAccountRequest;
import java.util.Map;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                userService.getUserById(userId)
        );
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        return ResponseEntity.ok(
                userService.updateProfile(userId, request)
        );
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        userService.changePassword(userId, request);

        return ResponseEntity.ok(Map.of(
                "message",
                "Password changed successfully"
        ));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody DeleteAccountRequest request
    ) {

        userService.deleteAccount(userId, request);

        return ResponseEntity.noContent().build();
    }
}