package com.carpool.carpool.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.carpool.carpool.dto.booking.BookingCreateRequest;
import com.carpool.carpool.dto.booking.BookingResponse;
import com.carpool.carpool.dto.booking.DriverRideSummary;
import com.carpool.carpool.entity.Booking;
import com.carpool.carpool.entity.Payment;
import com.carpool.carpool.entity.Ride;
import com.carpool.carpool.entity.User;
import com.carpool.carpool.enums.BookingStatus;
import com.carpool.carpool.enums.PaymentStatus;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.BookingRepository;
import com.carpool.carpool.repository.PaymentRepository;
import com.carpool.carpool.repository.RideRepository;
import com.carpool.carpool.repository.UserRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public BookingService(BookingRepository bookingRepository, RideRepository rideRepository,
                          UserRepository userRepository, PaymentRepository paymentRepository) {
        this.bookingRepository = bookingRepository;
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void createBooking(Long passengerId, BookingCreateRequest request) {
        Ride ride = lockRide(request.getRideId());
        requireOpen(ride);
        if (ride.getDriver().getUserId().equals(passengerId)) {
            throw new BusinessRuleException(null, "You cannot book your own ride.");
        }
        Integer seats = request.getSeatsRequested();
        if (seats == null || seats <= 0) {
            throw new BusinessRuleException("seatsRequested", "Request at least 1 seat.");
        }
        requireSeats(ride, seats);

        Booking booking = bookingRepository
                .findByRideRideIdAndPassengerUserId(ride.getRideId(), passengerId)
                .orElse(null);
        if (booking == null) {
            User passenger = userRepository.findById(passengerId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            booking = new Booking();
            booking.setRide(ride);
            booking.setPassenger(passenger);
        } else if (!is(booking, BookingStatus.REJECTED) && !is(booking, BookingStatus.CANCELLED)) {
            throw new BusinessRuleException(null, "You already have a booking for this ride.");
        }
        booking.setSeatsRequested(seats);
        booking.setBookingStatus(BookingStatus.PENDING.name());
        bookingRepository.save(booking);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void confirmBooking(Long bookingId, Long driverId) {
        Ride ride = lockRideOfBooking(bookingId);
        Booking booking = findBooking(bookingId);
        requireDriver(ride, driverId);
        requireOpen(ride);
        requirePending(booking);
        requireSeats(ride, booking.getSeatsRequested());

        booking.setBookingStatus(BookingStatus.CONFIRMED.name());
        ride.setAvailableSeats(ride.getAvailableSeats() - booking.getSeatsRequested());

        // One payment row per booking; it is reset if the booking is being reused
        Payment payment = paymentRepository.findByBookingBookingId(bookingId).orElseGet(Payment::new);
        payment.setBooking(booking);
        payment.setAmount(amountOf(booking));
        payment.setPaymentStatus(PaymentStatus.PENDING.name());
        payment.setPaymentMethod(null);
        payment.setPaymentDate(null);
        paymentRepository.save(payment);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void rejectBooking(Long bookingId, Long driverId) {
        Ride ride = lockRideOfBooking(bookingId);
        Booking booking = findBooking(bookingId);
        requireDriver(ride, driverId);
        requirePending(booking);
        booking.setBookingStatus(BookingStatus.REJECTED.name());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelBooking(Long bookingId, Long passengerId) {
        Ride ride = lockRideOfBooking(bookingId);
        Booking booking = findBooking(bookingId);
        if (!booking.getPassenger().getUserId().equals(passengerId)) {
            throw new ResourceNotFoundException("Booking not found");
        }
        if (!isCancellable(booking)) {
            throw new BusinessRuleException(null, "This booking can no longer be cancelled.");
        }
        if (is(booking, BookingStatus.CONFIRMED)) {
            ride.setAvailableSeats(ride.getAvailableSeats() + booking.getSeatsRequested());
            refundIfPaid(booking);
        }
        booking.setBookingStatus(BookingStatus.CANCELLED.name());
    }

    /** Called by RideService when a driver cancels a ride. Joins that transaction. */
    @Transactional
    public void cancelBookingsForRide(Long rideId) {
        for (Booking booking : bookingRepository.findByRideRideId(rideId)) {
            if (is(booking, BookingStatus.CONFIRMED)) {
                refundIfPaid(booking);
            }
            if (is(booking, BookingStatus.CONFIRMED) || is(booking, BookingStatus.PENDING)) {
                booking.setBookingStatus(BookingStatus.CANCELLED.name());
            }
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void completeRide(Long rideId, Long driverId) {
        Ride ride = lockRide(rideId);
        requireDriver(ride, driverId);
        if (!"ACTIVE".equals(ride.getStatus())) {
            throw new BusinessRuleException(null, "Only active rides can be completed.");
        }
        if (!RideFormats.hasDeparted(ride)) {
            throw new BusinessRuleException(null, "A ride can be completed only after its departure time.");
        }
        ride.setStatus("COMPLETED");
        for (Booking booking : bookingRepository.findByRideRideId(rideId)) {
            if (is(booking, BookingStatus.CONFIRMED)) {
                booking.setBookingStatus(BookingStatus.COMPLETED.name());
            } else if (is(booking, BookingStatus.PENDING)) {
                booking.setBookingStatus(BookingStatus.REJECTED.name());
            }
        }
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByPassenger(Long passengerId) {
        return bookingRepository.findByPassengerUserIdOrderByBookingDateDesc(passengerId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsForDriver(Long driverId) {
        return bookingRepository.findByRideDriverUserIdOrderByBookingDateDesc(driverId)
                .stream().map(this::toResponse).toList();
    }

    /** Returns null if this passenger has never booked the ride. */
    @Transactional(readOnly = true)
    public BookingResponse getBookingForRide(Long rideId, Long passengerId) {
        return bookingRepository.findByRideRideIdAndPassengerUserId(rideId, passengerId)
                .map(this::toResponse).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<DriverRideSummary> getActiveRidesForDriver(Long driverId) {
        System.out.println("Server time: " + java.time.LocalDateTime.now());
        return rideRepository
                .findByDriverUserIdAndStatusOrderByDepartureDateAscDepartureTimeAsc(driverId, "ACTIVE")
                .stream()
                .map(r -> new DriverRideSummary(r.getRideId(), RideFormats.route(r),
                        RideFormats.departure(r), RideFormats.hasDeparted(r)))
                .toList();
    }

    private Ride lockRide(Long rideId) {
        return rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));
    }

    private Ride lockRideOfBooking(Long bookingId) {
        return lockRide(bookingRepository.findRideIdByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found")));
    }

    private Booking findBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    private void requireDriver(Ride ride, Long driverId) {
        if (!ride.getDriver().getUserId().equals(driverId)) {
            throw new ResourceNotFoundException("Ride not found");
        }
    }

    private void requireOpen(Ride ride) {
        if (!"ACTIVE".equals(ride.getStatus()) || RideFormats.hasDeparted(ride)) {
            throw new BusinessRuleException(null, "This ride is no longer open for booking.");
        }
    }

    private void requirePending(Booking booking) {
        if (!is(booking, BookingStatus.PENDING)) {
            throw new BusinessRuleException(null, "Only pending requests can be accepted or rejected.");
        }
    }

    private void requireSeats(Ride ride, int seats) {
        if (seats > ride.getAvailableSeats()) {
            throw new BusinessRuleException("seatsRequested",
                    "Only " + ride.getAvailableSeats() + " seat(s) are available.");
        }
    }

    private boolean is(Booking booking, BookingStatus status) {
        return status.name().equals(booking.getBookingStatus());
    }

    private boolean isCancellable(Booking booking) {
        Ride ride = booking.getRide();
        return (is(booking, BookingStatus.PENDING) || is(booking, BookingStatus.CONFIRMED))
                && "ACTIVE".equals(ride.getStatus()) && !RideFormats.hasDeparted(ride);
    }

    private void refundIfPaid(Booking booking) {
        paymentRepository.findByBookingBookingId(booking.getBookingId())
                .filter(p -> PaymentStatus.PAID.name().equals(p.getPaymentStatus()))
                .ifPresent(p -> p.setPaymentStatus(PaymentStatus.REFUNDED.name()));
    }

    private BigDecimal amountOf(Booking booking) {
        return booking.getRide().getPricePerSeat()
                .multiply(BigDecimal.valueOf(booking.getSeatsRequested()));
    }

    private BookingResponse toResponse(Booking b) {
        Ride ride = b.getRide();
        Payment payment = paymentRepository.findByBookingBookingId(b.getBookingId()).orElse(null);
        String paymentStatus = payment == null ? null : payment.getPaymentStatus();
        boolean payable = (is(b, BookingStatus.CONFIRMED) || is(b, BookingStatus.COMPLETED))
                && !"CANCELLED".equals(ride.getStatus())
                && (PaymentStatus.PENDING.name().equals(paymentStatus)
                    || PaymentStatus.FAILED.name().equals(paymentStatus));
        return new BookingResponse(b.getBookingId(), ride.getRideId(),
                b.getPassenger().getUserId(), b.getPassenger().getFullName(),
                ride.getDriver().getUserId(), ride.getDriver().getFullName(),
                RideFormats.route(ride), RideFormats.departure(ride), b.getSeatsRequested(),
                payment == null ? amountOf(b) : payment.getAmount(),
                b.getBookingStatus(), ride.getStatus(), paymentStatus, isCancellable(b), payable);
    }
}