package com.example.couriertrack.service;

import com.example.couriertrack.dto.statistics.*;
import com.example.couriertrack.entity.Expense;
import com.example.couriertrack.entity.Income;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.WorkSession;
import com.example.couriertrack.enums.ExpenseType;
import com.example.couriertrack.enums.WorkSessionStatus;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.mapper.PlatformMapper;
import com.example.couriertrack.repository.ExpenseRepository;
import com.example.couriertrack.repository.IncomeRepository;
import com.example.couriertrack.repository.WorkSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final WorkSessionRepository workSessionRepository;
    private final PlatformService platformService;
    private final PlatformMapper platformMapper;

    public DashboardResponse getDashboard(
            StatisticsRequest request,
            Long userId
    ) {

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        validateDateRange(startDate, endDate);

        List<Income> incomes = incomeRepository
                .findAllByUserIdAndDateBetween(
                        userId,
                        startDate,
                        endDate
                );

        List<Expense> expenses = expenseRepository
                .findAllByUserIdAndDateBetween(
                        userId,
                        startDate,
                        endDate
                );

        List<WorkSession> sessions = workSessionRepository
                .findAllByUserIdAndStartTimeBetween(
                        userId,
                        startDate.atStartOfDay(),
                        endDate.atTime(23, 59, 59, 999999000)
                )
                .stream()
                .filter(session ->
                        session.getStatus()
                                == WorkSessionStatus.COMPLETED
                )
                .toList();

        Long platformId = request.getPlatformId();

        if (platformId != null) {

            platformService.findPlatformById(platformId);

            incomes = incomes.stream()
                    .filter(income -> matchesPlatform(
                            income.getPlatform(),
                            platformId
                    ))
                    .toList();

            expenses = expenses.stream()
                    .filter(expense -> matchesPlatform(
                            expense.getPlatform(),
                            platformId
                    ))
                    .toList();

            sessions = sessions.stream()
                    .filter(session -> matchesPlatform(
                            session.getPlatform(),
                            platformId
                    ))
                    .toList();
        }

        BigDecimal totalIncome = calculateTotalIncome(incomes);
        BigDecimal totalExpenses = calculateTotalExpenses(expenses);
        BigDecimal profit = totalIncome.subtract(totalExpenses);

        long workedMinutes = calculateWorkedMinutes(sessions);

        BigDecimal distanceKm = calculateDistance(sessions);

        long completedOrders = calculateCompletedOrders(sessions);

        return DashboardResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .profit(profit)
                .profitMargin(percentage(profit, totalIncome))
                .totalWorkedMinutes(workedMinutes)
                .totalDistanceKm(distanceKm)
                .totalCompletedOrders(completedOrders)
                .totalWorkSessions((long) sessions.size())
                .incomePerHour(perHour(totalIncome, workedMinutes))
                .profitPerHour(perHour(profit, workedMinutes))
                .incomePerKm(divide(totalIncome, distanceKm))
                .profitPerKm(divide(profit, distanceKm))
                .incomePerOrder(divide(
                        totalIncome,
                        BigDecimal.valueOf(completedOrders)
                ))
                .profitPerOrder(divide(
                        profit,
                        BigDecimal.valueOf(completedOrders)
                ))
                .dailyStatistics(buildDailyStatistics(
                        startDate,
                        endDate,
                        incomes,
                        expenses,
                        sessions
                ))
                .platformStatistics(buildPlatformStatistics(
                        incomes,
                        expenses,
                        sessions
                ))
                .expenseStatistics(buildExpenseStatistics(
                        expenses,
                        totalExpenses
                ))
                .build();
    }

    private BigDecimal calculateTotalIncome(List<Income> incomes) {

        return incomes.stream()
                .map(Income::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalExpenses(List<Expense> expenses) {

        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long calculateWorkedMinutes(List<WorkSession> sessions) {

        return sessions.stream()
                .mapToLong(session -> {

                    long duration = Duration.between(
                            session.getStartTime(),
                            session.getEndTime()
                    ).toMinutes();

                    return duration - session.getBreakMinutes();
                })
                .sum();
    }

    private BigDecimal calculateDistance(List<WorkSession> sessions) {

        return sessions.stream()
                .map(WorkSession::getDistanceKm)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long calculateCompletedOrders(List<WorkSession> sessions) {

        return sessions.stream()
                .mapToLong(WorkSession::getCompletedOrders)
                .sum();
    }

    private BigDecimal divide(
            BigDecimal numerator,
            BigDecimal denominator
    ) {

        if (denominator.signum() == 0) {
            return null;
        }

        return numerator.divide(
                denominator,
                2,
                RoundingMode.HALF_UP
        );
    }

    private BigDecimal percentage(
            BigDecimal amount,
            BigDecimal total
    ) {

        return divide(
                amount.multiply(BigDecimal.valueOf(100)),
                total
        );
    }

    private BigDecimal perHour(
            BigDecimal amount,
            long workedMinutes
    ) {

        return divide(
                amount.multiply(BigDecimal.valueOf(60)),
                BigDecimal.valueOf(workedMinutes)
        );
    }

    private boolean matchesPlatform(
            Platform platform,
            Long platformId
    ) {

        return platform != null
                && platform.getId().equals(platformId);
    }

    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null || endDate == null) {
            throw new BadRequestException(
                    "Start date and end date are required"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new BadRequestException(
                    "Start date must not be after end date"
            );
        }

        if (endDate.isAfter(LocalDate.now())) {
            throw new BadRequestException(
                    "End date cannot be in the future"
            );
        }

        if (ChronoUnit.DAYS.between(startDate, endDate) > 365) {
            throw new BadRequestException(
                    "Statistics period cannot exceed 366 days"
            );
        }
    }

    private List<DailyStatisticsResponse> buildDailyStatistics(
            LocalDate startDate,
            LocalDate endDate,
            List<Income> incomes,
            List<Expense> expenses,
            List<WorkSession> sessions
    ) {

        List<DailyStatisticsResponse> result = new ArrayList<>();

        for (LocalDate day = startDate;
             !day.isAfter(endDate);
             day = day.plusDays(1)) {

            LocalDate currentDate = day;

            List<Income> dailyIncomes = incomes.stream()
                    .filter(income ->
                            income.getDate().equals(currentDate)
                    )
                    .toList();

            List<Expense> dailyExpenses = expenses.stream()
                    .filter(expense ->
                            expense.getDate().equals(currentDate)
                    )
                    .toList();

            List<WorkSession> dailySessions = sessions.stream()
                    .filter(session ->
                            session.getStartTime()
                                    .toLocalDate()
                                    .equals(currentDate)
                    )
                    .toList();

            BigDecimal income = calculateTotalIncome(dailyIncomes);
            BigDecimal expense = calculateTotalExpenses(dailyExpenses);

            result.add(
                    DailyStatisticsResponse.builder()
                            .date(currentDate)
                            .totalIncome(income)
                            .totalExpenses(expense)
                            .profit(income.subtract(expense))
                            .workedMinutes(
                                    calculateWorkedMinutes(dailySessions)
                            )
                            .distanceKm(
                                    calculateDistance(dailySessions)
                            )
                            .completedOrders(
                                    calculateCompletedOrders(dailySessions)
                            )
                            .build()
            );
        }

        return result;
    }
    private List<PlatformStatisticsResponse> buildPlatformStatistics(
            List<Income> incomes,
            List<Expense> expenses,
            List<WorkSession> sessions
    ) {

        Map<Long, Platform> platforms = new TreeMap<>();

        incomes.forEach(income -> {

            Platform platform = income.getPlatform();

            if (platform != null) {
                platforms.put(platform.getId(), platform);
            }
        });

        expenses.forEach(expense -> {

            Platform platform = expense.getPlatform();

            if (platform != null) {
                platforms.put(platform.getId(), platform);
            }
        });

        sessions.forEach(session -> {

            Platform platform = session.getPlatform();

            if (platform != null) {
                platforms.put(platform.getId(), platform);
            }
        });

        List<PlatformStatisticsResponse> result = new ArrayList<>();

        for (Platform platform : platforms.values()) {

            Long platformId = platform.getId();

            List<Income> platformIncomes = incomes.stream()
                    .filter(income -> matchesPlatform(
                            income.getPlatform(),
                            platformId
                    ))
                    .toList();

            List<Expense> platformExpenses = expenses.stream()
                    .filter(expense -> matchesPlatform(
                            expense.getPlatform(),
                            platformId
                    ))
                    .toList();

            List<WorkSession> platformSessions = sessions.stream()
                    .filter(session -> matchesPlatform(
                            session.getPlatform(),
                            platformId
                    ))
                    .toList();

            BigDecimal income = calculateTotalIncome(platformIncomes);
            BigDecimal expense = calculateTotalExpenses(platformExpenses);
            BigDecimal profit = income.subtract(expense);

            long workedMinutes = calculateWorkedMinutes(platformSessions);

            result.add(
                    PlatformStatisticsResponse.builder()
                            .platform(platformMapper.toResponse(platform))
                            .totalIncome(income)
                            .totalExpenses(expense)
                            .profit(profit)
                            .workedMinutes(workedMinutes)
                            .completedOrders(
                                    calculateCompletedOrders(platformSessions)
                            )
                            .incomePerHour(perHour(income, workedMinutes))
                            .profitPerHour(perHour(profit, workedMinutes))
                            .build()
            );
        }

        return result;
    }
    private List<ExpenseCategoryStatisticsResponse> buildExpenseStatistics(
            List<Expense> expenses,
            BigDecimal totalExpenses
    ) {

        Map<ExpenseType, BigDecimal> categoryTotals =
                new EnumMap<>(ExpenseType.class);

        for (Expense expense : expenses) {

            categoryTotals.merge(
                    expense.getType(),
                    expense.getAmount(),
                    BigDecimal::add
            );
        }

        return categoryTotals.entrySet()
                .stream()
                .map(entry ->
                        ExpenseCategoryStatisticsResponse.builder()
                                .type(entry.getKey())
                                .totalAmount(entry.getValue())
                                .percentage(percentage(
                                        entry.getValue(),
                                        totalExpenses
                                ))
                                .build()
                )
                .sorted(
                        Comparator.comparing(
                                ExpenseCategoryStatisticsResponse
                                        ::getTotalAmount
                        ).reversed()
                )
                .toList();
    }
}