package com.example.couriertrack.repository;

import com.example.couriertrack.entity.Expense;
import com.example.couriertrack.enums.ExpenseType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByUserId(Long userId);

    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    List<Expense> findAllByUserIdAndDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Expense> findAllByUserIdAndVehicleId(
            Long userId,
            Long vehicleId
    );

    List<Expense> findAllByUserIdAndPlatformId(
            Long userId,
            Long platformId
    );

    List<Expense> findAllByUserIdAndType(
            Long userId,
            ExpenseType type
    );

    void deleteAllByUserId(Long userId);
}