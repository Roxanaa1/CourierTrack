package com.example.couriertrack.service;

import com.example.couriertrack.dto.platform.PlatformResponse;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.PlatformMapper;
import com.example.couriertrack.repository.PlatformRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlatformService {

    private final PlatformRepository platformRepository;
    private final PlatformMapper platformMapper;

    public List<PlatformResponse> getAllActivePlatforms() {

        return platformRepository.findAllByActiveTrue()
                .stream()
                .map(platformMapper::toResponse)
                .toList();
    }

    public PlatformResponse getPlatformById(Long id) {

        return platformMapper.toResponse(findPlatformById(id));
    }

    public Platform findPlatformById(Long id) {

        return platformRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Platform not found"
                        )
                );
    }

    public Platform findActivePlatformById(Long id) {

        Platform platform = findPlatformById(id);

        if (!platform.isActive()) {
            throw new BadRequestException(
                    "Platform is inactive"
            );
        }

        return platform;
    }
}