package com.example.couriertrack.dto.worksession;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartWorkSessionRequest {

    @Positive
    private Long vehicleId;

    @Positive
    private Long platformId;

    @Size(max = 500)
    private String description;
}