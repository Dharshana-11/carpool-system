package com.carpool.carpool.repository;

import com.carpool.carpool.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByOwnerUserIdOrderByVehicleIdDesc(Long ownerId);

    Optional<Vehicle> findByVehicleIdAndOwnerUserId(Long vehicleId, Long ownerId);

    boolean existsByVehicleNumber(String vehicleNumber);

    boolean existsByVehicleNumberAndVehicleIdNot(String vehicleNumber, Long vehicleId);

    long countByOwnerUserId(Long ownerId);
}