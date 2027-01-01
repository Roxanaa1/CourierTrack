package com.example.couriertrack.dto.worksession;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateWorkSessionRequest {

    @NotNull
    @PastOrPresent
    private LocalDateTime startTime;

    @NotNull
    @PastOrPresent
    private LocalDateTime endTime;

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

    @Positive
    private Long vehicleId;

    @Positive
    private Long platformId;
}
