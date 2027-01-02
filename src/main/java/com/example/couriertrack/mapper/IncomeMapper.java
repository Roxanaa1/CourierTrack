package com.example.couriertrack.mapper;

import com.example.couriertrack.dto.income.IncomeRequest;
import com.example.couriertrack.dto.income.IncomeResponse;
import com.example.couriertrack.entity.Income;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IncomeMapper {

    private final PlatformMapper platformMapper;

    public IncomeResponse toResponse(Income income) {

        if (income == null) {
            return null;
        }

        return IncomeResponse.builder()
                .id(income.getId())
                .amount(income.getAmount())
                .type(income.getType())
                .date(income.getDate())
                .description(income.getDescription())
                .platform(platformMapper.toResponse(income.getPlatform()))
                .createdAt(income.getCreatedAt())
                .build();
    }

    public Income toEntity(
            IncomeRequest request,
            User user,
            Platform platform
    ) {

        return Income.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .date(request.getDate())
                .description(request.getDescription())
                .user(user)
                .platform(platform)
                .build();
    }

    public void updateEntity(
            Income income,
            IncomeRequest request,
            Platform platform
    ) {

        income.setAmount(request.getAmount());
        income.setType(request.getType());
        income.setDate(request.getDate());
        income.setDescription(request.getDescription());
        income.setPlatform(platform);
    }
}