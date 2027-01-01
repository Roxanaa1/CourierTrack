package com.example.couriertrack.dto.worksession;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StopWorkSessionRequest {

    @NotNull
    @PositiveOrZero
    private Integer breakMinutes;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 8, fraction = 2)
    private BigDecimal distanceKm;

    @NotNull
    @PositiveOrZero
    private Integer completedOrders;

    @Size(max = 500)
    private String description;
}