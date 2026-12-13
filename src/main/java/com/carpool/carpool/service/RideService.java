package com.carpool.carpool.service;

import com.carpool.carpool.dto.ride.RideCreateRequest;
import com.carpool.carpool.dto.ride.RideResponse;
import com.carpool.carpool.entity.Ride;
import com.carpool.carpool.entity.RideStop;
import com.carpool.carpool.entity.User;
import com.carpool.carpool.entity.Vehicle;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.BookingRepository;
import com.carpool.carpool.repository.RideRepository;
import com.carpool.carpool.repository.RideStopRepository;
import com.carpool.carpool.repository.UserRepository;
import com.carpool.carpool.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class RideService {

    private static final String ACTIVE = "ACTIVE";
    private static final String CANCELLED = "CANCELLED";
    private static final String CONFIRMED = "CONFIRMED";
    private static final int MAX_STOPS = 10;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final RideRepository rideRepository;
    private final RideStopRepository rideStopRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    private final BookingService bookingService;

    public RideService(RideRepository rideRepository, RideStopRepository rideStopRepository,
                       VehicleRepository vehicleRepository, UserRepository userRepository,
                       BookingRepository bookingRepository, BookingService bookingService) {
        this.rideRepository = rideRepository;
        this.rideStopRepository = rideStopRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    // ---------- Publish ----------

    /** Saves the ride and its stops in ONE transaction: either both are saved or neither. */
    @Transactional
    public RideResponse publishRide(Long driverId, RideCreateRequest request) {
        User driver = userRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Vehicle vehicle = findOwnedVehicle(request.getVehicleId(), driverId);

        validateRide(request, vehicle);
        List<String> stopNames = cleanStops(request);

        Ride ride = new Ride();
        ride.setDriver(driver);
        ride.setVehicle(vehicle);
        applyDetails(ride, request);
        ride.setTotalSeats(request.getTotalSeats());
        ride.setAvailableSeats(request.getTotalSeats());   // initially all seats are free
        ride.setStatus(ACTIVE);

        ride = rideRepository.save(ride);
        saveStops(ride, stopNames);
        return toResponse(ride, stopNames);
    }

    // ---------- Edit ----------

    @Transactional(readOnly = true)
    public RideCreateRequest getRideForEdit(Long rideId, Long driverId) {
        Ride ride = findOwnedRide(rideId, driverId);
        if (!ACTIVE.equals(ride.getStatus())) {
            throw new BusinessRuleException(null, "Only active rides can be edited.");
        }
        RideCreateRequest form = new RideCreateRequest();
        form.setVehicleId(ride.getVehicle().getVehicleId());
        form.setSource(ride.getSource());
        form.setDestination(ride.getDestination());
        form.setDepartureDate(ride.getDepartureDate());
        form.setDepartureTime(ride.getDepartureTime());
        form.setTotalSeats(ride.getTotalSeats());
        form.setPricePerSeat(ride.getPricePerSeat());
        form.setDescription(ride.getDescription());

        List<String> names = new ArrayList<>();
        for (RideStop s : rideStopRepository.findByRideRideIdOrderByStopOrderAsc(rideId)) {
            names.add(s.getStopName());
        }
        form.setStops(names);
        return form;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateRide(Long rideId, Long driverId, RideCreateRequest request) {
        Ride ride = findOwnedRideForUpdate(rideId, driverId);
        if (!ACTIVE.equals(ride.getStatus())) {
            throw new BusinessRuleException(null, "Only active rides can be edited.");
        }
        Vehicle vehicle = findOwnedVehicle(request.getVehicleId(), driverId);

        // All checks first; the ride is changed only after every check has passed.
        validateRide(request, vehicle);
        List<String> stopNames = cleanStops(request);

        int confirmedSeats = (int) bookingRepository.sumSeatsByRideAndStatus(rideId, CONFIRMED);
        if (request.getTotalSeats() < confirmedSeats) {
            throw new BusinessRuleException("totalSeats",
                    confirmedSeats + " seat(s) are already confirmed. Total seats cannot be lower than that.");
        }

        ride.setVehicle(vehicle);
        applyDetails(ride, request);
        ride.setTotalSeats(request.getTotalSeats());
        ride.setAvailableSeats(request.getTotalSeats() - confirmedSeats);
        rideRepository.save(ride);

        rideStopRepository.deleteAllByRideId(rideId);   // executes immediately
        saveStops(ride, stopNames);
    }

    // ---------- Cancel ----------

    /** Soft cancel: the row is kept. Booking rows are not touched (contract option B). */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelRide(Long rideId, Long driverId) {
        Ride ride = findOwnedRideForUpdate(rideId, driverId);
        if (!ACTIVE.equals(ride.getStatus())) {
            throw new BusinessRuleException(null, "Only active rides can be cancelled.");
        }
        ride.setStatus(CANCELLED);
        bookingService.cancelBookingsForRide(rideId);
    }

    private Ride findOwnedRideForUpdate(Long rideId, Long driverId) {
        return rideRepository.findByIdForUpdate(rideId)
                .filter(r -> r.getDriver().getUserId().equals(driverId))
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));
    }

    // ---------- Queries ----------

    @Transactional(readOnly = true)
    public List<RideResponse> getRidesByDriver(Long driverId) {
        Map<Long, List<String>> stops = stopsByRide(driverId);
        return rideRepository.findByDriverUserIdOrderByDepartureDateDescDepartureTimeDesc(driverId)
                .stream()
                .map(r -> toResponse(r, stops.getOrDefault(r.getRideId(), List.of())))
                .toList();
    }

    /** Active rides whose departure is still in the future, soonest first. */
    @Transactional(readOnly = true)
    public List<RideResponse> getUpcomingRidesByDriver(Long driverId) {
        LocalDateTime now = LocalDateTime.now();
        Map<Long, List<String>> stops = stopsByRide(driverId);
        return rideRepository.findByDriverUserIdAndStatusOrderByDepartureDateAscDepartureTimeAsc(driverId, ACTIVE)
                .stream()
                .filter(r -> !LocalDateTime.of(r.getDepartureDate(), r.getDepartureTime()).isBefore(now))
                .map(r -> toResponse(r, stops.getOrDefault(r.getRideId(), List.of())))
                .toList();
    }

    // ---------- Helpers ----------

    private Ride findOwnedRide(Long rideId, Long driverId) {
        return rideRepository.findByRideIdAndDriverUserId(rideId, driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));
    }

    private Vehicle findOwnedVehicle(Long vehicleId, Long driverId) {
        return vehicleRepository.findByVehicleIdAndOwnerUserId(vehicleId, driverId)
                .orElseThrow(() -> new BusinessRuleException("vehicleId", "Select one of your own vehicles"));
    }

    private void validateRide(RideCreateRequest req, Vehicle vehicle) {
        if (req.getSource().trim().equalsIgnoreCase(req.getDestination().trim())) {
            throw new BusinessRuleException("destination", "Destination must be different from the source");
        }
        if (!LocalDateTime.of(req.getDepartureDate(), req.getDepartureTime()).isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("departureDate", "Departure must be in the future");
        }
        if (req.getTotalSeats() > vehicle.getSeatingCapacity()) {
            throw new BusinessRuleException("totalSeats",
                    "Total seats cannot exceed the vehicle's capacity (" + vehicle.getSeatingCapacity() + ")");
        }
    }

    /** Trims, drops blank entries, and checks length, count and duplicates. Order is preserved. */
    private List<String> cleanStops(RideCreateRequest req) {
        List<String> cleaned = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (req.getStops() != null) {
            for (String raw : req.getStops()) {
                if (raw == null || raw.isBlank()) {
                    continue;
                }
                String name = raw.trim();
                if (name.length() > 150) {
                    throw new BusinessRuleException("stops", "Each stop must be at most 150 characters");
                }
                if (!seen.add(name.toLowerCase(Locale.ROOT))) {
                    throw new BusinessRuleException("stops", "Stops must be different from each other");
                }
                cleaned.add(name);
            }
        }
        if (cleaned.size() > MAX_STOPS) {
            throw new BusinessRuleException("stops", "You can add at most " + MAX_STOPS + " stops");
        }
        return cleaned;
    }

    private void applyDetails(Ride ride, RideCreateRequest req) {
        ride.setSource(req.getSource().trim());
        ride.setDestination(req.getDestination().trim());
        ride.setDepartureDate(req.getDepartureDate());
        ride.setDepartureTime(req.getDepartureTime());
        ride.setPricePerSeat(req.getPricePerSeat().setScale(2, RoundingMode.HALF_UP));
        String desc = req.getDescription();
        ride.setDescription(desc == null || desc.isBlank() ? null : desc.trim());
    }

    private void saveStops(Ride ride, List<String> names) {
        List<RideStop> stops = new ArrayList<>();
        int order = 1;
        for (String name : names) {
            RideStop stop = new RideStop();
            stop.setRide(ride);
            stop.setStopName(name);
            stop.setStopOrder(order++);
            stops.add(stop);
        }
        rideStopRepository.saveAll(stops);
    }

    private Map<Long, List<String>> stopsByRide(Long driverId) {
        Map<Long, List<String>> map = new HashMap<>();
        for (RideStop s : rideStopRepository.findByRideDriverUserIdOrderByStopOrderAsc(driverId)) {
            map.computeIfAbsent(s.getRide().getRideId(), k -> new ArrayList<>()).add(s.getStopName());
        }
        return map;
    }

    private RideResponse toResponse(Ride r, List<String> stops) {
        Vehicle v = r.getVehicle();
        return new RideResponse(r.getRideId(), r.getSource(), r.getDestination(),
                r.getDepartureDate().format(DATE_FMT), r.getDepartureTime().format(TIME_FMT),
                v.getVehicleModel() + " (" + v.getVehicleNumber() + ")",
                r.getTotalSeats(), r.getAvailableSeats(), r.getPricePerSeat(),
                r.getDescription(), r.getStatus(), stops);
    }
}