package com.carpool.carpool.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.carpool.carpool.entity.Ride;

import jakarta.persistence.LockModeType;

public interface RideRepository extends JpaRepository<Ride, Long> {

    // Member 3: locks the ride row until the transaction ends (prevents overbooking)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Ride r where r.rideId = :rideId")
    Optional<Ride> findByIdForUpdate(@Param("rideId") Long rideId);

    // Ride Search - Member 2
    List<Ride> findByDepartureDateAndAvailableSeatsGreaterThanEqualAndStatusOrderByDepartureTimeAsc(
            LocalDate departureDate, Integer seatsRequired, String status);

    // Driver Management - Member 1
    List<Ride> findByDriverUserIdOrderByDepartureDateDescDepartureTimeDesc(Long driverId);

    List<Ride> findByDriverUserIdAndStatusOrderByDepartureDateAscDepartureTimeAsc(Long driverId, String status);

    Optional<Ride> findByRideIdAndDriverUserId(Long rideId, Long driverId);

    long countByDriverUserId(Long driverId);

    long countByDriverUserIdAndStatus(Long driverId, String status);

    boolean existsByVehicleVehicleId(Long vehicleId);

    boolean existsByVehicleVehicleIdAndStatusAndTotalSeatsGreaterThan(Long vehicleId, String status, Integer seats);
}