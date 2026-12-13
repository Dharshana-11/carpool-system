package com.carpool.carpool.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.carpool.carpool.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("select coalesce(sum(b.seatsRequested), 0) from Booking b "
            + "where b.ride.rideId = :rideId and b.bookingStatus = :status")
    long sumSeatsByRideAndStatus(@Param("rideId") Long rideId, @Param("status") String status);

    // Reads only the ride id, so the ride can be locked before anything else is loaded
    @Query("select b.ride.rideId from Booking b where b.bookingId = :bookingId")
    Optional<Long> findRideIdByBookingId(@Param("bookingId") Long bookingId);

    Optional<Booking> findByRideRideIdAndPassengerUserId(Long rideId, Long passengerId);

    List<Booking> findByRideRideId(Long rideId);

    List<Booking> findByPassengerUserIdOrderByBookingDateDesc(Long passengerId);

    List<Booking> findByRideDriverUserIdOrderByBookingDateDesc(Long driverId);
}