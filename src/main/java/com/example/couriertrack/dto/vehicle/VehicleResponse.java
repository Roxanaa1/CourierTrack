package com.example.couriertrack.dto.vehicle;

import com.example.couriertrack.enums.VehicleType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {

    private Long id;

    private String name;

    private VehicleType type;

    private String brand;

    private String model;

    private String registrationNumber;

    private boolean active;
}