package com.carpool.carpool.dto.booking;

import java.math.BigDecimal;

public class BookingResponse {

    private final Long bookingId;
    private final Long rideId;
    private final Long passengerId;
    private final String passengerName;
    private final Long driverId;
    private final String driverName;
    private final String route;
    private final String departure;
    private final int seats;
    private final BigDecimal amount;
    private final String status;
    private final String rideStatus;
    private final String paymentStatus;
    private final boolean cancellable;
    private final boolean payable;

    public BookingResponse(Long bookingId, Long rideId, Long passengerId, String passengerName,
                           Long driverId, String driverName, String route, String departure,
                           int seats, BigDecimal amount, String status, String rideStatus,
                           String paymentStatus, boolean cancellable, boolean payable) {
        this.bookingId = bookingId;
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.driverId = driverId;
        this.driverName = driverName;
        this.route = route;
        this.departure = departure;
        this.seats = seats;
        this.amount = amount;
        this.status = status;
        this.rideStatus = rideStatus;
        this.paymentStatus = paymentStatus;
        this.cancellable = cancellable;
        this.payable = payable;
    }

    public Long getBookingId() { return bookingId; }
    public Long getRideId() { return rideId; }
    public Long getPassengerId() { return passengerId; }
    public String getPassengerName() { return passengerName; }
    public Long getDriverId() { return driverId; }
    public String getDriverName() { return driverName; }
    public String getRoute() { return route; }
    public String getDeparture() { return departure; }
    public int getSeats() { return seats; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getRideStatus() { return rideStatus; }
    public String getPaymentStatus() { return paymentStatus; }
    public boolean isCancellable() { return cancellable; }
    public boolean isPayable() { return payable; }
}