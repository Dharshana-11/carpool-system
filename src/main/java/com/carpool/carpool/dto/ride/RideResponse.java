package com.carpool.carpool.dto.ride;

import java.math.BigDecimal;
import java.util.List;

public class RideResponse {

    private final Long rideId;
    private final String source;
    private final String destination;
    private final String departureDate;   // already formatted for display
    private final String departureTime;
    private final String vehicleLabel;
    private final Integer totalSeats;
    private final Integer availableSeats;
    private final BigDecimal pricePerSeat;
    private final String description;
    private final String status;
    private final List<String> stops;

    public RideResponse(Long rideId, String source, String destination, String departureDate,
                        String departureTime, String vehicleLabel, Integer totalSeats,
                        Integer availableSeats, BigDecimal pricePerSeat, String description,
                        String status, List<String> stops) {
        this.rideId = rideId;
        this.source = source;
        this.destination = destination;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.vehicleLabel = vehicleLabel;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.pricePerSeat = pricePerSeat;
        this.description = description;
        this.status = status;
        this.stops = stops;
    }

    public Long getRideId() { return rideId; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDepartureDate() { return departureDate; }
    public String getDepartureTime() { return departureTime; }
    public String getVehicleLabel() { return vehicleLabel; }
    public Integer getTotalSeats() { return totalSeats; }
    public Integer getAvailableSeats() { return availableSeats; }
    public BigDecimal getPricePerSeat() { return pricePerSeat; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public List<String> getStops() { return stops; }

    public boolean isActive() { return "ACTIVE".equals(status); }
}