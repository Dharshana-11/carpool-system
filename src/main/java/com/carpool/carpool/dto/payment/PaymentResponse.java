package com.carpool.carpool.dto.payment;

import java.math.BigDecimal;

public class PaymentResponse {

    private final Long paymentId;
    private final Long bookingId;
    private final String route;
    private final int seats;
    private final BigDecimal amount;
    private final String status;
    private final String method;
    private final String paymentDate;
    private final boolean payable;

    public PaymentResponse(Long paymentId, Long bookingId, String route, int seats, BigDecimal amount,
                           String status, String method, String paymentDate, boolean payable) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.route = route;
        this.seats = seats;
        this.amount = amount;
        this.status = status;
        this.method = method;
        this.paymentDate = paymentDate;
        this.payable = payable;
    }

    public Long getPaymentId() { return paymentId; }
    public Long getBookingId() { return bookingId; }
    public String getRoute() { return route; }
    public int getSeats() { return seats; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getMethod() { return method; }
    public String getPaymentDate() { return paymentDate; }
    public boolean isPayable() { return payable; }
}