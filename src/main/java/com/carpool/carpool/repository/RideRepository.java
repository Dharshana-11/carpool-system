package com.carpool.carpool.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.carpool.carpool.entity.Ride;

public interface RideRepository extends JpaRepository<Ride, Long> {

    // Ride Search - Member 2
    List<Ride> findByDepartureDateAndAvailableSeatsGreaterThanEqualAndStatusOrderByDepartureTimeAsc(
            LocalDate departureDate, Integer seatsRequired, String status);

    // Driver Management - Member 1
    List<Ride> findByDriverUserIdOrderByDepartureDateDescDepartureTimeDesc(Long driverId);

    List<Ride> findByDriverUserIdAndStatusOrderByDepartureDateAscDepartureTimeAsc(
            Long driverId, String status);

    Optional<Ride> findByRideIdAndDriverUserId(Long rideId, Long driverId);

    long countByDriverUserId(Long driverId);

    long countByDriverUserIdAndStatus(Long driverId, String status);

    boolean existsByVehicleVehicleId(Long vehicleId);

    boolean existsByVehicleVehicleIdAndStatusAndTotalSeatsGreaterThan(
            Long vehicleId, String status, Integer seats);
}