package com.carpool.carpool.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import com.carpool.carpool.entity.RideStop;

public interface RideStopRepository
        extends JpaRepository<RideStop, Long> {

    List<RideStop> findByRideRideIdOrderByStopOrderAsc(Long rideId);

    List<RideStop> findByRideRideIdOrderByStopOrderAsc(Long rideId);

    // All stops of all rides of one driver, loaded in a single query (avoids one query per ride)
    List<RideStop> findByRideDriverUserIdOrderByStopOrderAsc(Long driverId);

    // Runs the DELETE immediately, so re-inserting stops with the same (ride_id, stop_order)
    // can't hit the unique constraint.
    @Modifying(flushAutomatically = true)
    @Query("delete from RideStop s where s.ride.rideId = :rideId")
    void deleteAllByRideId(@Param("rideId") Long rideId);
}