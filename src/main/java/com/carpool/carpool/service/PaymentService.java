package com.carpool.carpool.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.carpool.carpool.dto.payment.PaymentResponse;
import com.carpool.carpool.entity.Booking;
import com.carpool.carpool.entity.Payment;
import com.carpool.carpool.enums.BookingStatus;
import com.carpool.carpool.enums.PaymentMethod;
import com.carpool.carpool.enums.PaymentStatus;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.BookingRepository;
import com.carpool.carpool.repository.PaymentRepository;
import com.carpool.carpool.repository.RideRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final RideRepository rideRepository;

    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository,
                          RideRepository rideRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.rideRepository = rideRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PaymentResponse processSimulatedPayment(Long bookingId, Long passengerId, String paymentMethod) {
        return processSimulatedPayment(bookingId, passengerId, paymentMethod, true);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PaymentResponse processSimulatedPayment(Long bookingId, Long passengerId,
                                                   String paymentMethod, boolean success) {
        // Lock the ride first: this blocks double clicks and simultaneous cancellation
        Long rideId = bookingRepository.findRideIdByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));

        Payment payment = findOwned(bookingId, passengerId);
        Booking booking = payment.getBooking();
        boolean eligible = BookingStatus.CONFIRMED.name().equals(booking.getBookingStatus())
                || BookingStatus.COMPLETED.name().equals(booking.getBookingStatus());
        if (!eligible || "CANCELLED".equals(booking.getRide().getStatus())) {
            throw new BusinessRuleException(null, "This booking is not eligible for payment.");
        }
        if (!isUnpaid(payment)) {
            throw new BusinessRuleException(null, "This booking has already been paid.");
        }
        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(paymentMethod);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new BusinessRuleException("paymentMethod", "Choose a valid payment method.");
        }
        payment.setPaymentMethod(method.name());
        payment.setPaymentStatus((success ? PaymentStatus.PAID : PaymentStatus.FAILED).name());
        payment.setPaymentDate(LocalDateTime.now());
        return toResponse(payment);
    }

    /** Internal use only: does not check who is asking. */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBooking(Long bookingId) {
        return toResponse(paymentRepository.findByBookingBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found")));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentForPassenger(Long bookingId, Long passengerId) {
        return toResponse(findOwned(bookingId, passengerId));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByPassenger(Long passengerId) {
        return paymentRepository.findByBookingPassengerUserIdOrderByPaymentIdDesc(passengerId)
                .stream().map(this::toResponse).toList();
    }

    private Payment findOwned(Long bookingId, Long passengerId) {
        return paymentRepository.findByBookingBookingId(bookingId)
                .filter(p -> p.getBooking().getPassenger().getUserId().equals(passengerId))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
    }

    private boolean isUnpaid(Payment p) {
        return PaymentStatus.PENDING.name().equals(p.getPaymentStatus())
                || PaymentStatus.FAILED.name().equals(p.getPaymentStatus());
    }

    private PaymentResponse toResponse(Payment p) {
        Booking b = p.getBooking();
        boolean payable = isUnpaid(p)
                && (BookingStatus.CONFIRMED.name().equals(b.getBookingStatus())
                    || BookingStatus.COMPLETED.name().equals(b.getBookingStatus()))
                && !"CANCELLED".equals(b.getRide().getStatus());
        return new PaymentResponse(p.getPaymentId(), b.getBookingId(), RideFormats.route(b.getRide()),
                b.getSeatsRequested(), p.getAmount(), p.getPaymentStatus(), p.getPaymentMethod(),
                p.getPaymentDate() == null ? null : p.getPaymentDate().format(RideFormats.DATE_TIME),
                payable);
    }
}