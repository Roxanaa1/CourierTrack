package com.example.couriertrack.controller;

import com.example.couriertrack.dto.expense.ExpenseRequest;
import com.example.couriertrack.dto.expense.ExpenseResponse;
import com.example.couriertrack.enums.ExpenseType;
import com.example.couriertrack.service.ExpenseService;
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
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                expenseService.getAllExpenses(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                expenseService.getExpenseById(id, userId)
        );
    }

    @GetMapping("/range")
    public ResponseEntity<List<ExpenseResponse>> getByDateRange(
            @AuthenticationPrincipal Long userId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {

        return ResponseEntity.ok(
                expenseService.getExpensesByDateRange(
                        userId,
                        startDate,
                        endDate
                )
        );
    }

    @GetMapping("/platform/{platformId}")
    public ResponseEntity<List<ExpenseResponse>> getByPlatform(
            @PathVariable Long platformId,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                expenseService.getExpensesByPlatform(
                        userId,
                        platformId
                )
        );
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<ExpenseResponse>> getByVehicle(
            @PathVariable Long vehicleId,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                expenseService.getExpensesByVehicle(
                        userId,
                        vehicleId
                )
        );
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<ExpenseResponse>> getByType(
            @PathVariable ExpenseType type,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                expenseService.getExpensesByType(
                        userId,
                        type
                )
        );
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(
                        request,
                        userId
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal Long userId
    ) {

        return ResponseEntity.ok(
                expenseService.updateExpense(
                        id,
                        request,
                        userId
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {

        expenseService.deleteExpense(id, userId);

        return ResponseEntity.noContent().build();
    }
}