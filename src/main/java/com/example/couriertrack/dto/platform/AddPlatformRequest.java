package com.example.couriertrack.dto.platform;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AddPlatformRequest {

    @NotNull(message = "Platform ID is required")
    @Positive(message = "Platform ID must be positive")
    private Long platformId;
}