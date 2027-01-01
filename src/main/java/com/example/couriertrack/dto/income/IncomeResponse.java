package com.example.couriertrack.dto.income;

import com.example.couriertrack.enums.IncomeType;
import com.example.couriertrack.dto.platform.PlatformResponse;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncomeResponse {

    private Long id;

    private BigDecimal amount;

    private IncomeType type;

    private LocalDate date;

    private String description;

    private PlatformResponse platform;

    private LocalDateTime createdAt;
}