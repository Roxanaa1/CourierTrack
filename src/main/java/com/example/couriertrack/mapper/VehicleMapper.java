package com.example.couriertrack.mapper;

import com.example.couriertrack.dto.vehicle.VehicleRequest;
import com.example.couriertrack.dto.vehicle.VehicleResponse;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    public VehicleResponse toResponse(Vehicle vehicle) {

        if (vehicle == null) {
            return null;
        }

        return VehicleResponse.builder()
                .id(vehicle.getId())
                .name(vehicle.getName())
                .type(vehicle.getType())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .registrationNumber(vehicle.getRegistrationNumber())
                .active(vehicle.isActive())
                .build();
    }

    public Vehicle toEntity(VehicleRequest request, User user) {

        return Vehicle.builder()
                .name(request.getName())
                .type(request.getType())
                .brand(request.getBrand())
                .model(request.getModel())
                .registrationNumber(request.getRegistrationNumber())
                .active(true)
                .user(user)
                .build();
    }

    public void updateEntity(Vehicle vehicle, VehicleRequest request) {

        vehicle.setName(request.getName());
        vehicle.setType(request.getType());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setRegistrationNumber(request.getRegistrationNumber());
    }
}
