
package com.carpool.carpool.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.carpool.carpool.dto.ride.RideSearchDTO;
import com.carpool.carpool.entity.Ride;
import com.carpool.carpool.entity.RideStop;
import com.carpool.carpool.repository.RideRepository;
import com.carpool.carpool.repository.RideStopRepository;

@Service
public class RideSearchService {

    private final RideRepository rideRepository;
    private final RideStopRepository rideStopRepository;

    public RideSearchService(
            RideRepository rideRepository,
            RideStopRepository rideStopRepository) {

        this.rideRepository = rideRepository;
        this.rideStopRepository = rideStopRepository;
    }

    public List<Ride> searchRides(RideSearchDTO searchDTO) {

        if (searchDTO == null
                || searchDTO.getSource() == null
                || searchDTO.getDestination() == null
                || searchDTO.getDepartureDate() == null
                || searchDTO.getSeatsRequired() == null
                || searchDTO.getSeatsRequired() <= 0) {

            throw new IllegalArgumentException(
                    "Please enter valid search details."
            );
        }

        String source = searchDTO.getSource().trim();
        String destination = searchDTO.getDestination().trim();

        if (source.isEmpty() || destination.isEmpty()
                || source.equalsIgnoreCase(destination)) {

            throw new IllegalArgumentException(
                    "Source and destination must be different."
            );
        }

        List<Ride> rides =
                rideRepository
                .findByDepartureDateAndAvailableSeatsGreaterThanEqualAndStatusOrderByDepartureTimeAsc(
                        searchDTO.getDepartureDate(),
                        searchDTO.getSeatsRequired(),
                        "ACTIVE"
                );

        List<Ride> matchingRides = new ArrayList<>();

        for (Ride ride : rides) {

            List<RideStop> stops =
                    rideStopRepository
                    .findByRideRideIdOrderByStopOrderAsc(
                            ride.getRideId()
                    );

            List<String> route = new ArrayList<>();

            route.add(ride.getSource());

            for (RideStop stop : stops) {
                route.add(stop.getStopName());
            }

            route.add(ride.getDestination());

            int sourceIndex = -1;
            int destinationIndex = -1;

            for (int i = 0; i < route.size(); i++) {

                String location = route.get(i).trim();

                if (sourceIndex == -1
                        && location.equalsIgnoreCase(source)) {
                    sourceIndex = i;
                }

                if (destinationIndex == -1
                        && location.equalsIgnoreCase(destination)) {
                    destinationIndex = i;
                }
            }

            if (sourceIndex != -1
                    && destinationIndex > sourceIndex) {

                matchingRides.add(ride);
            }
        }

        return matchingRides;
    }

    public Ride getRideById(Long rideId) {
    return rideRepository.findById(rideId)
            .orElseThrow(() ->
                new IllegalArgumentException("Ride not found."));
}
}
