package com.example.couriertrack.mapper;

import com.example.couriertrack.dto.platform.PlatformResponse;
import com.example.couriertrack.dto.platform.UserPlatformResponse;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.entity.UserPlatform;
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

    public UserPlatformResponse toUserPlatformResponse(
            UserPlatform userPlatform
    ) {

        return UserPlatformResponse.builder()
                .id(userPlatform.getId())
                .platformId(userPlatform.getPlatform().getId())
                .platformName(userPlatform.getPlatform().getName())
                .active(userPlatform.isActive())
                .createdAt(userPlatform.getCreatedAt())
                .build();
    }
}