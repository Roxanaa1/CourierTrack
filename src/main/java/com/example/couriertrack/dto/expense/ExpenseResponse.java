package com.example.couriertrack.dto.expense;

import com.example.couriertrack.enums.ExpenseType;
import com.example.couriertrack.dto.platform.PlatformResponse;
import com.example.couriertrack.dto.vehicle.VehicleResponse;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {

    private Long id;

    private BigDecimal amount;

    private ExpenseType type;

    private LocalDate date;

    private String description;

    private VehicleResponse vehicle;

    private PlatformResponse platform;

    private LocalDateTime createdAt;
}