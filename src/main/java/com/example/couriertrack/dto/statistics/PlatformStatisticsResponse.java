package com.example.couriertrack.dto.statistics;

import com.example.couriertrack.dto.platform.PlatformResponse;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformStatisticsResponse {

    private PlatformResponse platform;

    private BigDecimal totalIncome;

    private BigDecimal totalExpenses;

    private BigDecimal profit;

    private Long workedMinutes;

    private Long completedOrders;

    private BigDecimal incomePerHour;

    private BigDecimal profitPerHour;
}