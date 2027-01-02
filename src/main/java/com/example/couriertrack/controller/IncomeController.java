package com.example.couriertrack.controller;

import com.example.couriertrack.dto.income.IncomeRequest;
import com.example.couriertrack.dto.income.IncomeResponse;
import com.example.couriertrack.enums.IncomeType;
import com.example.couriertrack.service.IncomeService;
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
@RequestMapping("/api/incomes")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    @GetMapping
    public ResponseEntity<List<IncomeResponse>> getAllIncomes(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                incomeService.getAllIncomes(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponse> getIncomeById(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                incomeService.getIncomeById(id, userId)
        );
    }

    @GetMapping("/range")
    public ResponseEntity<List<IncomeResponse>> getByDateRange(
            @AuthenticationPrincipal Long userId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {

        return ResponseEntity.ok(
                incomeService.getIncomesByDateRange(
                        userId,
                        startDate,
                        endDate
                )
        );
    }

    @GetMapping("/platform/{platformId}")
    public ResponseEntity<List<IncomeResponse>> getByPlatform(
            @PathVariable Long platformId,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                incomeService.getIncomesByPlatform(
                        userId,
                        platformId
                )
        );
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<IncomeResponse>> getByType(
            @PathVariable IncomeType type,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                incomeService.getIncomesByType(
                        userId,
                        type
                )
        );
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> createIncome(
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.createIncome(
                        request,
                        userId
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> updateIncome(
            @PathVariable Long id,
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                incomeService.updateIncome(
                        id,
                        request,
                        userId
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        incomeService.deleteIncome(id, userId);

        return ResponseEntity.noContent().build();
    }
}