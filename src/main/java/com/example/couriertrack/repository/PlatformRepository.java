package com.example.couriertrack.repository;

import com.example.couriertrack.entity.Platform;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlatformRepository extends JpaRepository<Platform, Long> {

    Optional<Platform> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Platform> findAllByActiveTrue();
}