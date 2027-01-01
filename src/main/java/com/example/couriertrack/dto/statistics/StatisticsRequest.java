package com.example.couriertrack.dto.statistics;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatisticsRequest {

    @NotNull(message = "Start date is required")
    @PastOrPresent
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @PastOrPresent
    private LocalDate endDate;

    @Positive
    private Long platformId;

    @Positive
    private Long vehicleId;
}