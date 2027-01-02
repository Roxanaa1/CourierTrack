package com.example.couriertrack.service;

import com.example.couriertrack.dto.worksession.StartWorkSessionRequest;
import com.example.couriertrack.dto.worksession.StopWorkSessionRequest;
import com.example.couriertrack.dto.worksession.UpdateWorkSessionRequest;
import com.example.couriertrack.dto.worksession.WorkSessionResponse;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.Vehicle;
import com.example.couriertrack.entity.WorkSession;
import com.example.couriertrack.enums.WorkSessionStatus;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ConflictException;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.WorkSessionMapper;
import com.example.couriertrack.repository.UserRepository;
import com.example.couriertrack.repository.WorkSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkSessionService {

    private final WorkSessionRepository workSessionRepository;
    private final UserRepository userRepository;
    private final WorkSessionMapper workSessionMapper;
    private final VehicleService vehicleService;
    private final PlatformService platformService;

    public List<WorkSessionResponse> getAllWorkSessions(
            Long userId
    ) {

        return workSessionRepository.findAllByUserId(userId)
                .stream()
                .map(workSessionMapper::toResponse)
                .toList();
    }

    public WorkSessionResponse getWorkSessionById(
            Long sessionId,
            Long userId
    ) {

        return workSessionMapper.toResponse(
                findWorkSessionById(sessionId, userId)
        );
    }

    public WorkSessionResponse getActiveWorkSession(
            Long userId
    ) {

        return workSessionRepository
                .findByUserIdAndStatus(
                        userId,
                        WorkSessionStatus.IN_PROGRESS
                )
                .map(workSessionMapper::toResponse)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No active work session found"
                        )
                );
    }

    public List<WorkSessionResponse> getWorkSessionsByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate.isAfter(endDate)) {
            throw new BadRequestException(
                    "Start date must not be after end date"
            );
        }

        return workSessionRepository
                .findAllByUserIdAndStartTimeBetween(
                        userId,
                        startDate.atStartOfDay(),
                        endDate.atTime(23, 59, 59, 999999000)
                )
                .stream()
                .map(workSessionMapper::toResponse)
                .toList();
    }

    @Transactional
    public WorkSessionResponse startWorkSession(
            StartWorkSessionRequest request,
            Long userId
    ) {

        User user = lockUser(userId);

        boolean hasActiveSession = workSessionRepository
                .existsByUserIdAndStatus(
                        userId,
                        WorkSessionStatus.IN_PROGRESS
                );

        if (hasActiveSession) {
            throw new ConflictException(
                    "You already have an active work session"
            );
        }

        Vehicle vehicle = request.getVehicleId() == null
                ? null
                : vehicleService.findActiveVehicleById(
                request.getVehicleId(),
                userId
        );

        Platform platform = request.getPlatformId() == null
                ? null
                : platformService.findActiveUserPlatform(
                request.getPlatformId(),
                userId
        );

        WorkSession session = workSessionMapper.toEntity(
                request,
                user,
                vehicle,
                platform,
                LocalDateTime.now()
        );

        return workSessionMapper.toResponse(
                workSessionRepository.save(session)
        );
    }

    @Transactional
    public WorkSessionResponse stopWorkSession(
            Long sessionId,
            StopWorkSessionRequest request,
            Long userId
    ) {

        lockUser(userId);

        WorkSession session = findWorkSessionById(
                sessionId,
                userId
        );

        validateActiveSession(session);

        LocalDateTime endTime = LocalDateTime.now();

        validateSessionDuration(
                session.getStartTime(),
                endTime,
                request.getBreakMinutes()
        );

        workSessionMapper.completeEntity(
                session,
                request,
                endTime
        );

        return workSessionMapper.toResponse(
                workSessionRepository.save(session)
        );
    }

    @Transactional
    public WorkSessionResponse cancelWorkSession(
            Long sessionId,
            Long userId
    ) {

        lockUser(userId);

        WorkSession session = findWorkSessionById(
                sessionId,
                userId
        );

        validateActiveSession(session);

        session.setEndTime(LocalDateTime.now());
        session.setStatus(WorkSessionStatus.CANCELED);

        return workSessionMapper.toResponse(
                workSessionRepository.save(session)
        );
    }

    @Transactional
    public WorkSessionResponse updateWorkSession(
            Long sessionId,
            UpdateWorkSessionRequest request,
            Long userId
    ) {

        lockUser(userId);

        WorkSession session = findWorkSessionById(
                sessionId,
                userId
        );

        if (session.getStatus() != WorkSessionStatus.COMPLETED) {
            throw new ConflictException(
                    "Only completed work sessions can be updated"
            );
        }

        validateSessionDuration(
                request.getStartTime(),
                request.getEndTime(),
                request.getBreakMinutes()
        );

        Vehicle vehicle = request.getVehicleId() == null
                ? null
                : vehicleService.findVehicleById(
                request.getVehicleId(),
                userId
        );

        Platform platform = request.getPlatformId() == null
                ? null
                : platformService.findPlatformById(
                request.getPlatformId()
        );

        workSessionMapper.updateEntity(
                session,
                request,
                vehicle,
                platform
        );

        return workSessionMapper.toResponse(
                workSessionRepository.save(session)
        );
    }

    @Transactional
    public void deleteWorkSession(
            Long sessionId,
            Long userId
    ) {

        lockUser(userId);

        WorkSession session = findWorkSessionById(
                sessionId,
                userId
        );

        if (session.getStatus() == WorkSessionStatus.IN_PROGRESS) {
            throw new ConflictException(
                    "An active work session cannot be deleted"
            );
        }

        workSessionRepository.delete(session);
    }

    private WorkSession findWorkSessionById(
            Long sessionId,
            Long userId
    ) {

        return workSessionRepository
                .findByIdAndUserId(sessionId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Work session not found"
                        )
                );
    }

    private User lockUser(Long userId) {

        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
    }

    private void validateActiveSession(WorkSession session) {

        if (session.getStatus() != WorkSessionStatus.IN_PROGRESS) {
            throw new ConflictException(
                    "Work session is not active"
            );
        }
    }

    private void validateSessionDuration(
            LocalDateTime startTime,
            LocalDateTime endTime,
            Integer breakMinutes
    ) {

        if (!endTime.isAfter(startTime)) {
            throw new BadRequestException(
                    "End time must be after start time"
            );
        }

        long durationMinutes = Duration.between(
                startTime,
                endTime
        ).toMinutes();

        if (breakMinutes < 0 || breakMinutes > durationMinutes) {
            throw new BadRequestException(
                    "Invalid break duration"
            );
        }
    }
}