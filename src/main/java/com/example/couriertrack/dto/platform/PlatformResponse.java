package com.example.couriertrack.dto.platform;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformResponse {

    private Long id;

    private String name;

    private boolean active;
}