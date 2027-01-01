package com.example.couriertrack.dto.statistics;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal totalIncome;

    private BigDecimal totalExpenses;

    private BigDecimal profit;

    private BigDecimal profitMargin;

    private Long totalWorkedMinutes;

    private BigDecimal totalDistanceKm;

    private Long totalCompletedOrders;

    private Long totalWorkSessions;

    private BigDecimal incomePerHour;

    private BigDecimal profitPerHour;

    private BigDecimal incomePerKm;

    private BigDecimal profitPerKm;

    private BigDecimal incomePerOrder;

    private BigDecimal profitPerOrder;

    private List<DailyStatisticsResponse> dailyStatistics;

    private List<PlatformStatisticsResponse> platformStatistics;

    private List<ExpenseCategoryStatisticsResponse> expenseStatistics;
}