package com.example.couriertrack.mapper;

import com.example.couriertrack.dto.expense.ExpenseRequest;
import com.example.couriertrack.dto.expense.ExpenseResponse;
import com.example.couriertrack.entity.Expense;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.Vehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExpenseMapper {

    private final PlatformMapper platformMapper;
    private final VehicleMapper vehicleMapper;

    public ExpenseResponse toResponse(Expense expense) {

        if (expense == null) {
            return null;
        }

        return ExpenseResponse.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .type(expense.getType())
                .date(expense.getDate())
                .description(expense.getDescription())
                .vehicle(vehicleMapper.toResponse(expense.getVehicle()))
                .platform(platformMapper.toResponse(expense.getPlatform()))
                .createdAt(expense.getCreatedAt())
                .build();
    }

    public Expense toEntity(
            ExpenseRequest request,
            User user,
            Vehicle vehicle,
            Platform platform
    ) {

        return Expense.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .date(request.getDate())
                .description(request.getDescription())
                .user(user)
                .vehicle(vehicle)
                .platform(platform)
                .build();
    }

    public void updateEntity(
            Expense expense,
            ExpenseRequest request,
            Vehicle vehicle,
            Platform platform
    ) {

        expense.setAmount(request.getAmount());
        expense.setType(request.getType());
        expense.setDate(request.getDate());
        expense.setDescription(request.getDescription());
        expense.setVehicle(vehicle);
        expense.setPlatform(platform);
    }
}