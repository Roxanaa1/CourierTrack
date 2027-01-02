package com.example.couriertrack.dto.platform;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdatePlatformRequest {

    @NotNull(message = "Active status is required")
    private Boolean active;
}