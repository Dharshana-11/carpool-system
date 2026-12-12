
package com.carpool.carpool.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpool.carpool.entity.Ride;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByDepartureDateAndAvailableSeatsGreaterThanEqualAndStatusOrderByDepartureTimeAsc(
            LocalDate departureDate,
            Integer seatsRequired,
            String status
    );
}
