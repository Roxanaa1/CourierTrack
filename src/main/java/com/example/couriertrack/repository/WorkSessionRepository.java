package com.example.couriertrack.repository;

import com.example.couriertrack.entity.WorkSession;
import com.example.couriertrack.enums.WorkSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WorkSessionRepository extends JpaRepository<WorkSession, Long> {

    List<WorkSession> findAllByUserId(Long userId);

    Optional<WorkSession> findByIdAndUserId(
            Long id,
            Long userId
    );

    boolean existsByUserIdAndStatus(
            Long userId,
            WorkSessionStatus status
    );

    Optional<WorkSession> findByUserIdAndStatus(
            Long userId,
            WorkSessionStatus status
    );

    List<WorkSession> findAllByUserIdAndStartTimeBetween(
            Long userId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    void deleteAllByUserId(Long userId);
}