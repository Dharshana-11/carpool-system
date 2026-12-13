
package com.carpool.carpool.dto.ride;

import java.time.LocalDate;

public class RideSearchDTO {

    private String source;
    private String destination;
    private LocalDate departureDate;
    private Integer seatsRequired;

    public RideSearchDTO() {
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }

    public Integer getSeatsRequired() {
        return seatsRequired;
    }

    public void setSeatsRequired(Integer seatsRequired) {
        this.seatsRequired = seatsRequired;
    }
}
