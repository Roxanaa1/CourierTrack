package com.example.couriertrack.service;

import com.example.couriertrack.dto.expense.ExpenseRequest;
import com.example.couriertrack.dto.expense.ExpenseResponse;
import com.example.couriertrack.entity.Expense;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.Vehicle;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.ExpenseMapper;
import com.example.couriertrack.repository.ExpenseRepository;
import com.example.couriertrack.enums.ExpenseType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final UserService userService;
    private final VehicleService vehicleService;
    private final PlatformService platformService;

    public List<ExpenseResponse> getAllExpenses(Long userId) {

        return expenseRepository.findAllByUserId(userId)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    public ExpenseResponse getExpenseById(
            Long expenseId,
            Long userId
    ) {

        return expenseMapper.toResponse(
                findExpenseById(expenseId, userId)
        );
    }

    public List<ExpenseResponse> getExpensesByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate.isAfter(endDate)) {
            throw new BadRequestException(
                    "Start date must not be after end date"
            );
        }

        return expenseRepository
                .findAllByUserIdAndDateBetween(
                        userId,
                        startDate,
                        endDate
                )
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByPlatform(
            Long userId,
            Long platformId
    ) {

        platformService.findPlatformById(platformId);

        return expenseRepository
                .findAllByUserIdAndPlatformId(userId, platformId)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    public List<ExpenseResponse> getExpensesByVehicle(
            Long userId,
            Long vehicleId
    ) {

        vehicleService.findVehicleById(vehicleId, userId);

        return expenseRepository
                .findAllByUserIdAndVehicleId(userId, vehicleId)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    @Transactional
    public ExpenseResponse createExpense(
            ExpenseRequest request,
            Long userId
    ) {

        User user = userService.findUserById(userId);

        Vehicle vehicle = resolveVehicle(
                request.getVehicleId(),
                userId
        );

        Platform platform = resolvePlatform(
                request.getPlatformId(),
                userId
        );

        Expense expense = expenseMapper.toEntity(
                request,
                user,
                vehicle,
                platform
        );

        return expenseMapper.toResponse(
                expenseRepository.save(expense)
        );
    }

    @Transactional
    public ExpenseResponse updateExpense(
            Long expenseId,
            ExpenseRequest request,
            Long userId
    ) {

        Expense expense = findExpenseById(expenseId, userId);

        Vehicle vehicle = resolveVehicle(
                request.getVehicleId(),
                userId
        );

        Platform platform;

        if (expense.getPlatform() != null
                && expense.getPlatform().getId()
                .equals(request.getPlatformId())) {

            platform = expense.getPlatform();

        } else {

            platform = resolvePlatform(
                    request.getPlatformId(),
                    userId
            );
        }

        expenseMapper.updateEntity(
                expense,
                request,
                vehicle,
                platform
        );

        return expenseMapper.toResponse(
                expenseRepository.save(expense)
        );
    }

    @Transactional
    public void deleteExpense(Long expenseId, Long userId) {

        Expense expense = findExpenseById(expenseId, userId);

        expenseRepository.delete(expense);
    }

    private Expense findExpenseById(
            Long expenseId,
            Long userId
    ) {

        return expenseRepository
                .findByIdAndUserId(expenseId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Expense not found"
                        )
                );
    }

    private Vehicle resolveVehicle(
            Long vehicleId,
            Long userId
    ) {

        if (vehicleId == null) {
            return null;
        }

        return vehicleService.findVehicleById(
                vehicleId,
                userId
        );
    }

    private Platform resolvePlatform(
            Long platformId,
            Long userId
    ) {

        if (platformId == null) {
            return null;
        }

        return platformService.findActiveUserPlatform(
                platformId,
                userId
        );
    }

    public List<ExpenseResponse> getExpensesByType(
            Long userId,
            ExpenseType type
    ) {

        return expenseRepository
                .findAllByUserIdAndType(userId, type)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }
}