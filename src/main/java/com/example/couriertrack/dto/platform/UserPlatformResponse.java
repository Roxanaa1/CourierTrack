package com.example.couriertrack.dto.platform;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPlatformResponse {

    private Long id;
    private Long platformId;
    private String platformName;
    private boolean active;
    private LocalDateTime createdAt;
}