package com.example.couriertrack.dto.worksession;

import com.example.couriertrack.enums.WorkSessionStatus;
import com.example.couriertrack.dto.vehicle.VehicleResponse;
import com.example.couriertrack.dto.platform.PlatformResponse;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkSessionResponse {

    private Long id;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer breakMinutes;

    private Long durationMinutes;

    private Long workedMinutes;

    private BigDecimal distanceKm;

    private Integer completedOrders;

    private WorkSessionStatus status;

    private String description;

    private VehicleResponse vehicle;

    private PlatformResponse platform;

    private LocalDateTime createdAt;
}