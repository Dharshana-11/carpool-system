package com.carpool.carpool.repository;

import com.carpool.carpool.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Added by Member 1 (see shared-contract-changes.md, section 5). Member 3: keep this
    // when you add your own methods. If you already added it, delete one copy when merging.
    @Query("select coalesce(sum(b.seatsRequested), 0) from Booking b " +
           "where b.ride.rideId = :rideId and b.bookingStatus = :status")
    long sumSeatsByRideAndStatus(@Param("rideId") Long rideId, @Param("status") String status);
}