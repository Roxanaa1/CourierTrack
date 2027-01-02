package com.example.couriertrack.mapper;

import com.example.couriertrack.dto.platform.PlatformResponse;
import com.example.couriertrack.entity.Platform;
import org.springframework.stereotype.Component;

@Component
public class PlatformMapper {

    public PlatformResponse toResponse(Platform platform) {

        if (platform == null) {
            return null;
        }

        return PlatformResponse.builder()
                .id(platform.getId())
                .name(platform.getName())
                .active(platform.isActive())
                .build();
    }
}