package com.carpool.carpool.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.carpool.carpool.dto.booking.BookingResponse;
import com.carpool.carpool.dto.ride.RideSearchDTO;
import com.carpool.carpool.entity.Ride;
import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.BookingService;
import com.carpool.carpool.service.ReviewService;
import com.carpool.carpool.service.RideSearchService;

@Controller
@RequestMapping("/rides")
public class RideSearchController {

    private final RideSearchService rideSearchService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public RideSearchController(RideSearchService rideSearchService, BookingService bookingService,
                                ReviewService reviewService) {
        this.rideSearchService = rideSearchService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @GetMapping("/search")
    public String showSearchPage(Model model) {
        model.addAttribute("searchDTO", new RideSearchDTO());
        return "rides/search";
    }

    @GetMapping("/results")
    public String searchRides(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departureDate,
            @RequestParam Integer seatsRequired,
            Model model) {
        RideSearchDTO searchDTO = new RideSearchDTO();
        searchDTO.setSource(source);
        searchDTO.setDestination(destination);
        searchDTO.setDepartureDate(departureDate);
        searchDTO.setSeatsRequired(seatsRequired);
        model.addAttribute("searchDTO", searchDTO);
        try {
            List<Ride> rides = rideSearchService.searchRides(searchDTO);
            model.addAttribute("rides", rides);
            return "rides/results";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "rides/search";
        }
    }

    @GetMapping("/details/{rideId}")
    public String showRideDetails(@PathVariable Long rideId,
                                  @AuthenticationPrincipal CustomUserDetails currentUser,
                                  Model model) {
        Ride ride;
        try {
            ride = rideSearchService.getRideById(rideId);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "rides/search";
        }
        boolean ownRide = false;
        BookingResponse booking = null;
        if (currentUser != null) {
            ownRide = ride.getDriver().getUserId().equals(currentUser.getUserId());
            booking = bookingService.getBookingForRide(rideId, currentUser.getUserId());
        }
        boolean open = "ACTIVE".equals(ride.getStatus())
                && ride.getAvailableSeats() > 0
                && LocalDateTime.of(ride.getDepartureDate(), ride.getDepartureTime()).isAfter(LocalDateTime.now());
        boolean mayRequest = booking == null
                || "REJECTED".equals(booking.getStatus())
                || "CANCELLED".equals(booking.getStatus());

        model.addAttribute("ride", ride);
        model.addAttribute("ownRide", ownRide);
        model.addAttribute("booking", booking);
        model.addAttribute("open", open);
        model.addAttribute("canRequest", open && !ownRide && mayRequest);
        model.addAttribute("driverRating", reviewService.getRatingSummary(ride.getDriver().getUserId()));
        return "rides/details";
    }
}