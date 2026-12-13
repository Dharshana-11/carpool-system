package com.carpool.carpool.dto.booking;

public class DriverRideSummary {

    private final Long rideId;
    private final String route;
    private final String departure;
    private final boolean completable;

    public DriverRideSummary(Long rideId, String route, String departure, boolean completable) {
        this.rideId = rideId;
        this.route = route;
        this.departure = departure;
        this.completable = completable;
    }

    public Long getRideId() { return rideId; }
    public String getRoute() { return route; }
    public String getDeparture() { return departure; }
    public boolean isCompletable() { return completable; }
}