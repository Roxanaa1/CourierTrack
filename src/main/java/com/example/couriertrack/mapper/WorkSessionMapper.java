package com.example.couriertrack.mapper;

import com.example.couriertrack.dto.worksession.StartWorkSessionRequest;
import com.example.couriertrack.dto.worksession.StopWorkSessionRequest;
import com.example.couriertrack.dto.worksession.UpdateWorkSessionRequest;
import com.example.couriertrack.dto.worksession.WorkSessionResponse;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.Vehicle;
import com.example.couriertrack.entity.WorkSession;
import com.example.couriertrack.enums.WorkSessionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class WorkSessionMapper {

    private final VehicleMapper vehicleMapper;
    private final PlatformMapper platformMapper;

    public WorkSessionResponse toResponse(WorkSession session) {

        if (session == null) {
            return null;
        }

        Long durationMinutes = null;
        Long workedMinutes = null;

        if (session.getStartTime() != null
                && session.getEndTime() != null) {

            durationMinutes = Duration.between(
                    session.getStartTime(),
                    session.getEndTime()
            ).toMinutes();

            workedMinutes = durationMinutes
                    - session.getBreakMinutes();
        }

        return WorkSessionResponse.builder()
                .id(session.getId())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .breakMinutes(session.getBreakMinutes())
                .durationMinutes(durationMinutes)
                .workedMinutes(workedMinutes)
                .distanceKm(session.getDistanceKm())
                .completedOrders(session.getCompletedOrders())
                .status(session.getStatus())
                .description(session.getDescription())
                .vehicle(vehicleMapper.toResponse(session.getVehicle()))
                .platform(platformMapper.toResponse(session.getPlatform()))
                .createdAt(session.getCreatedAt())
                .build();
    }

    public WorkSession toEntity(
            StartWorkSessionRequest request,
            User user,
            Vehicle vehicle,
            Platform platform,
            LocalDateTime startTime
    ) {

        return WorkSession.builder()
                .startTime(startTime)
                .description(request.getDescription())
                .status(WorkSessionStatus.IN_PROGRESS)
                .user(user)
                .vehicle(vehicle)
                .platform(platform)
                .build();
    }

    public void completeEntity(
            WorkSession session,
            StopWorkSessionRequest request,
            LocalDateTime endTime
    ) {

        session.setEndTime(endTime);
        session.setBreakMinutes(request.getBreakMinutes());
        session.setDistanceKm(request.getDistanceKm());
        session.setCompletedOrders(request.getCompletedOrders());

        if (request.getDescription() != null) {
            session.setDescription(request.getDescription());
        }

        session.setStatus(WorkSessionStatus.COMPLETED);
    }

    public void updateEntity(
            WorkSession session,
            UpdateWorkSessionRequest request,
            Vehicle vehicle,
            Platform platform
    ) {

        session.setStartTime(request.getStartTime());
        session.setEndTime(request.getEndTime());
        session.setBreakMinutes(request.getBreakMinutes());
        session.setDistanceKm(request.getDistanceKm());
        session.setCompletedOrders(request.getCompletedOrders());
        session.setDescription(request.getDescription());
        session.setVehicle(vehicle);
        session.setPlatform(platform);
    }
}