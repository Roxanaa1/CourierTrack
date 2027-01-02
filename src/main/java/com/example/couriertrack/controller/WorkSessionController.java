package com.example.couriertrack.controller;

import com.example.couriertrack.dto.worksession.*;
import com.example.couriertrack.service.WorkSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/work-sessions")
@RequiredArgsConstructor
public class WorkSessionController {

    private final WorkSessionService workSessionService;

    @GetMapping
    public ResponseEntity<List<WorkSessionResponse>> getAllWorkSessions(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                workSessionService.getAllWorkSessions(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkSessionResponse> getWorkSessionById(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                workSessionService.getWorkSessionById(id, userId)
        );
    }

    @GetMapping("/active")
    public ResponseEntity<WorkSessionResponse> getActiveWorkSession(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                workSessionService.getActiveWorkSession(userId)
        );
    }

    @GetMapping("/range")
    public ResponseEntity<List<WorkSessionResponse>> getByDateRange(
            @AuthenticationPrincipal Long userId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {

        return ResponseEntity.ok(
                workSessionService.getWorkSessionsByDateRange(
                        userId,
                        startDate,
                        endDate
                )
        );
    }

    @PostMapping("/start")
    public ResponseEntity<WorkSessionResponse> startWorkSession(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody StartWorkSessionRequest request
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workSessionService.startWorkSession(
                        request,
                        userId
                ));
    }

    @PatchMapping("/{id}/stop")
    public ResponseEntity<WorkSessionResponse> stopWorkSession(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody StopWorkSessionRequest request
    ) {

        return ResponseEntity.ok(
                workSessionService.stopWorkSession(
                        id,
                        request,
                        userId
                )
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<WorkSessionResponse> cancelWorkSession(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                workSessionService.cancelWorkSession(id, userId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkSessionResponse> updateWorkSession(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UpdateWorkSessionRequest request
    ) {

        return ResponseEntity.ok(
                workSessionService.updateWorkSession(
                        id,
                        request,
                        userId
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkSession(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        workSessionService.deleteWorkSession(id, userId);

        return ResponseEntity.noContent().build();
    }
}