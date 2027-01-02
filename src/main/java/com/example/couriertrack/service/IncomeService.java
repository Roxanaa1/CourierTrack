package com.example.couriertrack.service;

import com.example.couriertrack.dto.income.IncomeRequest;
import com.example.couriertrack.dto.income.IncomeResponse;
import com.example.couriertrack.entity.Income;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.IncomeMapper;
import com.example.couriertrack.repository.IncomeRepository;
import com.example.couriertrack.enums.IncomeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final IncomeMapper incomeMapper;
    private final UserService userService;
    private final PlatformService platformService;

    public List<IncomeResponse> getAllIncomes(Long userId) {

        return incomeRepository.findAllByUserId(userId)
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }

    public IncomeResponse getIncomeById(
            Long incomeId,
            Long userId
    ) {

        return incomeMapper.toResponse(
                findIncomeById(incomeId, userId)
        );
    }

    public List<IncomeResponse> getIncomesByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate.isAfter(endDate)) {
            throw new BadRequestException(
                    "Start date must not be after end date"
            );
        }

        return incomeRepository
                .findAllByUserIdAndDateBetween(
                        userId,
                        startDate,
                        endDate
                )
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }

    public List<IncomeResponse> getIncomesByPlatform(
            Long userId,
            Long platformId
    ) {

        platformService.findPlatformById(platformId);

        return incomeRepository
                .findAllByUserIdAndPlatformId(userId, platformId)
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }

    @Transactional
    public IncomeResponse createIncome(
            IncomeRequest request,
            Long userId
    ) {

        User user = userService.findUserById(userId);

        Platform platform = platformService
                .findActiveUserPlatform(
                        request.getPlatformId(),
                        userId
                );

        Income income = incomeMapper.toEntity(
                request,
                user,
                platform
        );

        return incomeMapper.toResponse(
                incomeRepository.save(income)
        );
    }

    @Transactional
    public IncomeResponse updateIncome(
            Long incomeId,
            IncomeRequest request,
            Long userId
    ) {

        Income income = findIncomeById(incomeId, userId);

        Platform platform;

        if (income.getPlatform().getId()
                .equals(request.getPlatformId())) {

            platform = income.getPlatform();

        } else {

            platform = platformService.findActiveUserPlatform(
                    request.getPlatformId(),
                    userId
            );
        }

        incomeMapper.updateEntity(
                income,
                request,
                platform
        );

        return incomeMapper.toResponse(
                incomeRepository.save(income)
        );
    }

    @Transactional
    public void deleteIncome(Long incomeId, Long userId) {

        Income income = findIncomeById(incomeId, userId);

        incomeRepository.delete(income);
    }

    private Income findIncomeById(
            Long incomeId,
            Long userId
    ) {

        return incomeRepository
                .findByIdAndUserId(incomeId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Income not found"
                        )
                );
    }

    public List<IncomeResponse> getIncomesByType(
            Long userId,
            IncomeType type
    ) {

        return incomeRepository
                .findAllByUserIdAndType(userId, type)
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }
}