package com.example.couriertrack.dto.vehicle;

import com.example.couriertrack.enums.VehicleType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleRequest {

    @NotBlank(message = "Vehicle name is required")
    @Size(max = 100)
    private String name;

    @NotNull(message = "Vehicle type is required")
    private VehicleType type;

    @Size(max = 50)
    private String brand;

    @Size(max = 50)
    private String model;

    @Size(max = 20)
    private String registrationNumber;
}