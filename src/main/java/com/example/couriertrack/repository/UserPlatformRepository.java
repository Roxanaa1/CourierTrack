package com.example.couriertrack.repository;

import com.example.couriertrack.entity.UserPlatform;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPlatformRepository
        extends JpaRepository<UserPlatform, Long> {

    List<UserPlatform> findAllByUserId(Long userId);

    Optional<UserPlatform> findByUserIdAndPlatformId(
            Long userId,
            Long platformId
    );

    Optional<UserPlatform> findByIdAndUserId(
            Long id,
            Long userId
    );

    void deleteAllByUserId(Long userId);
}