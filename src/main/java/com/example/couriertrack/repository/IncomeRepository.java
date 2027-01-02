package com.example.couriertrack.repository;

import com.example.couriertrack.entity.Income;
import com.example.couriertrack.enums.IncomeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findAllByUserId(Long userId);

    Optional<Income> findByIdAndUserId(Long id, Long userId);

    List<Income> findAllByUserIdAndDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Income> findAllByUserIdAndPlatformId(
            Long userId,
            Long platformId
    );

    List<Income> findAllByUserIdAndType(
            Long userId,
            IncomeType type
    );

    void deleteAllByUserId(Long userId);
}
