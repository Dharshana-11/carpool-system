
package com.carpool.carpool.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpool.carpool.entity.RideStop;

public interface RideStopRepository
        extends JpaRepository<RideStop, Long> {

    List<RideStop> findByRideRideIdOrderByStopOrderAsc(Long rideId);

}
