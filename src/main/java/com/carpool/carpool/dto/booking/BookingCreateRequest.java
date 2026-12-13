package com.carpool.carpool.dto.booking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookingCreateRequest {

    @NotNull(message = "Ride is required")
    private Long rideId;

    @NotNull(message = "Enter the number of seats")
    @Min(value = 1, message = "Request at least 1 seat")
    private Integer seatsRequested;

    public Long getRideId() { return rideId; }
    public void setRideId(Long rideId) { this.rideId = rideId; }
    public Integer getSeatsRequested() { return seatsRequested; }
    public void setSeatsRequested(Integer seatsRequested) { this.seatsRequested = seatsRequested; }
}