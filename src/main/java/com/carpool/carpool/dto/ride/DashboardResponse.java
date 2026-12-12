package com.carpool.carpool.dto.ride;

import java.util.List;

public class DashboardResponse {

    private final String fullName;
    private final long totalVehicles;
    private final long totalRides;
    private final long activeRides;
    private final long upcomingRides;
    private final List<RideResponse> nextRides;

    public DashboardResponse(String fullName, long totalVehicles, long totalRides,
                             long activeRides, long upcomingRides, List<RideResponse> nextRides) {
        this.fullName = fullName;
        this.totalVehicles = totalVehicles;
        this.totalRides = totalRides;
        this.activeRides = activeRides;
        this.upcomingRides = upcomingRides;
        this.nextRides = nextRides;
    }

    public String getFullName() { return fullName; }
    public long getTotalVehicles() { return totalVehicles; }
    public long getTotalRides() { return totalRides; }
    public long getActiveRides() { return activeRides; }
    public long getUpcomingRides() { return upcomingRides; }
    public List<RideResponse> getNextRides() { return nextRides; }
}