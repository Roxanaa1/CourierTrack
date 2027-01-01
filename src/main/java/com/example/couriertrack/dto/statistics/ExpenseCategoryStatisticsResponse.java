package com.example.couriertrack.dto.statistics;

import com.example.couriertrack.enums.ExpenseType;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseCategoryStatisticsResponse {

    private ExpenseType type;

    private BigDecimal totalAmount;

    private BigDecimal percentage;
}