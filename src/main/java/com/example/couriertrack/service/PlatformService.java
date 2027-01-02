package com.example.couriertrack.service;

import com.example.couriertrack.dto.platform.PlatformResponse;
import com.example.couriertrack.entity.Platform;
import com.example.couriertrack.exception.BadRequestException;
import com.example.couriertrack.exception.ResourceNotFoundException;
import com.example.couriertrack.mapper.PlatformMapper;
import com.example.couriertrack.repository.PlatformRepository;
import com.example.couriertrack.dto.platform.AddPlatformRequest;
import com.example.couriertrack.dto.platform.UpdatePlatformRequest;
import com.example.couriertrack.dto.platform.UserPlatformResponse;
import com.example.couriertrack.entity.User;
import com.example.couriertrack.entity.UserPlatform;
import com.example.couriertrack.repository.UserRepository;
import com.example.couriertrack.repository.UserPlatformRepository;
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
    private final UserRepository userRepository;
    private final UserPlatformRepository userPlatformRepository;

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

    public List<UserPlatformResponse> getUserPlatforms(Long userId) {

        return userPlatformRepository.findAllByUserId(userId)
                .stream()
                .map(platformMapper::toUserPlatformResponse)
                .toList();
    }

    @Transactional
    public UserPlatformResponse addPlatform(
            Long userId,
            AddPlatformRequest request
    ) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        Platform platform = findActivePlatformById(
                request.getPlatformId()
        );

        if (userPlatformRepository.findByUserIdAndPlatformId(
                userId,
                platform.getId()
        ).isPresent()) {

            throw new BadRequestException(
                    "Platform is already associated with your account"
            );
        }

        UserPlatform userPlatform = UserPlatform.builder()
                .user(user)
                .platform(platform)
                .active(true)
                .build();

        return platformMapper.toUserPlatformResponse(
                userPlatformRepository.save(userPlatform)
        );
    }

    @Transactional
    public UserPlatformResponse updatePlatform(
            Long userId,
            Long userPlatformId,
            UpdatePlatformRequest request
    ) {

        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        UserPlatform userPlatform = userPlatformRepository
                .findByIdAndUserId(userPlatformId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User platform not found"
                        )
                );

        if (request.getActive()
                && !userPlatform.getPlatform().isActive()) {

            throw new BadRequestException(
                    "Platform is not available"
            );
        }

        userPlatform.setActive(request.getActive());

        return platformMapper.toUserPlatformResponse(
                userPlatformRepository.save(userPlatform)
        );
    }

    public Platform findActiveUserPlatform(
            Long platformId,
            Long userId
    ) {

        Platform platform = findActivePlatformById(platformId);

        UserPlatform userPlatform = userPlatformRepository
                .findByUserIdAndPlatformId(userId, platformId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Platform is not associated with your account"
                        )
                );

        if (!userPlatform.isActive()) {
            throw new BadRequestException(
                    "Your platform is inactive"
            );
        }

        return platform;
    }
}