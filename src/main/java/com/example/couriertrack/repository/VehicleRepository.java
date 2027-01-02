package com.example.couriertrack.repository;

import com.example.couriertrack.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findAllByUserId(Long userId);

    List<Vehicle> findAllByUserIdAndActiveTrue(Long userId);

    Optional<Vehicle> findByIdAndUserId(Long id, Long userId);

    void deleteAllByUserId(Long userId);
}