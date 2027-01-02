package com.example.couriertrack.service;

import com.example.couriertrack.dto.vehicle.VehicleRequest;
import com.example.couriertrack.dto.vehicle.VehicleResponse;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.Vehicle;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.VehicleMapper;
import com.example.couriertrack.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final UserService userService;

    public List<VehicleResponse> getAllVehicles(Long userId) {

        return vehicleRepository.findAllByUserId(userId)
                .stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }

    public List<VehicleResponse> getActiveVehicles(Long userId) {

        return vehicleRepository
                .findAllByUserIdAndActiveTrue(userId)
                .stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }

    public VehicleResponse getVehicleById(
            Long vehicleId,
            Long userId
    ) {

        return vehicleMapper.toResponse(
                findVehicleById(vehicleId, userId)
        );
    }

    @Transactional
    public VehicleResponse createVehicle(
            VehicleRequest request,
            Long userId
    ) {

        User user = userService.findUserById(userId);

        Vehicle vehicle = vehicleMapper.toEntity(
                request,
                user
        );

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        return vehicleMapper.toResponse(savedVehicle);
    }

    @Transactional
    public VehicleResponse updateVehicle(
            Long vehicleId,
            VehicleRequest request,
            Long userId
    ) {

        Vehicle vehicle = findVehicleById(vehicleId, userId);

        vehicleMapper.updateEntity(vehicle, request);

        return vehicleMapper.toResponse(
                vehicleRepository.save(vehicle)
        );
    }

    @Transactional
    public VehicleResponse deactivateVehicle(
            Long vehicleId,
            Long userId
    ) {

        Vehicle vehicle = findVehicleById(vehicleId, userId);

        vehicle.setActive(false);

        return vehicleMapper.toResponse(
                vehicleRepository.save(vehicle)
        );
    }

    @Transactional
    public VehicleResponse activateVehicle(
            Long vehicleId,
            Long userId
    ) {

        Vehicle vehicle = findVehicleById(vehicleId, userId);

        vehicle.setActive(true);

        return vehicleMapper.toResponse(
                vehicleRepository.save(vehicle)
        );
    }

    public Vehicle findVehicleById(
            Long vehicleId,
            Long userId
    ) {

        return vehicleRepository
                .findByIdAndUserId(vehicleId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicle not found"
                        )
                );
    }

    public Vehicle findActiveVehicleById(
            Long vehicleId,
            Long userId
    ) {

        Vehicle vehicle = findVehicleById(vehicleId, userId);

        if (!vehicle.isActive()) {
            throw new BadRequestException(
                    "Vehicle is inactive"
            );
        }

        return vehicle;
    }
}