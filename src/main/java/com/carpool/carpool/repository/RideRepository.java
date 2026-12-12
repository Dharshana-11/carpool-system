package com.carpool.carpool.repository;

import com.carpool.carpool.entity.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByDriverUserIdOrderByDepartureDateDescDepartureTimeDesc(Long driverId);

    List<Ride> findByDriverUserIdAndStatusOrderByDepartureDateAscDepartureTimeAsc(Long driverId, String status);

    // Ownership is part of the query: another driver's ride simply isn't found.
    Optional<Ride> findByRideIdAndDriverUserId(Long rideId, Long driverId);

    long countByDriverUserId(Long driverId);

    long countByDriverUserIdAndStatus(Long driverId, String status);

    boolean existsByVehicleVehicleId(Long vehicleId);

    boolean existsByVehicleVehicleIdAndStatusAndTotalSeatsGreaterThan(Long vehicleId, String status, Integer seats);
}