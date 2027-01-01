package com.example.couriertrack.dto.statistics;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyStatisticsResponse {

    private LocalDate date;

    private BigDecimal totalIncome;

    private BigDecimal totalExpenses;

    private BigDecimal profit;

    private Long workedMinutes;

    private BigDecimal distanceKm;

    private Long completedOrders;
}