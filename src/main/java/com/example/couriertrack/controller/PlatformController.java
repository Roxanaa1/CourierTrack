package com.example.couriertrack.controller;

import com.example.couriertrack.dto.platform.*;
import com.example.couriertrack.service.PlatformService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlatformController {

    private final PlatformService platformService;

    @GetMapping("/platforms")
    public ResponseEntity<List<PlatformResponse>>
    getAvailablePlatforms() {

        return ResponseEntity.ok(
                platformService.getAllActivePlatforms()
        );
    }

    @GetMapping("/users/me/platforms")
    public ResponseEntity<List<UserPlatformResponse>>
    getUserPlatforms(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                platformService.getUserPlatforms(userId)
        );
    }

    @PostMapping("/users/me/platforms")
    public ResponseEntity<UserPlatformResponse> addPlatform(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody AddPlatformRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(platformService.addPlatform(userId, request));
    }

    @PatchMapping("/users/me/platforms/{id}")
    public ResponseEntity<UserPlatformResponse> updatePlatform(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @Valid @RequestBody UpdatePlatformRequest request
    ) {

        return ResponseEntity.ok(
                platformService.updatePlatform(userId, id, request)
        );
    }
}