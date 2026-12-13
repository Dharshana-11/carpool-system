package com.carpool.carpool.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.carpool.carpool.dto.booking.BookingCreateRequest;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.BookingService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public String create(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @Valid @ModelAttribute("bookingCreateRequest") BookingCreateRequest request,
                         BindingResult bindingResult, RedirectAttributes redirect) {
        if (request.getRideId() == null) {
            return "redirect:/rides/search";
        }
        String back = "redirect:/rides/details/" + request.getRideId();
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("errorMessage", "Enter a valid number of seats (at least 1).");
            return back;
        }
        try {
            bookingService.createBooking(currentUser.getUserId(), request);
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
            return back;
        }
        redirect.addFlashAttribute("successMessage", "Booking request sent to the driver.");
        return "redirect:/bookings/my-bookings";
    }

    @GetMapping("/my-bookings")
    public String myBookings(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("bookings", bookingService.getBookingsByPassenger(currentUser.getUserId()));
        return "bookings/my-bookings";
    }

    @GetMapping("/requests")
    public String requests(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("bookings", bookingService.getBookingsForDriver(currentUser.getUserId()));
        model.addAttribute("activeRides", bookingService.getActiveRidesForDriver(currentUser.getUserId()));
        return "bookings/requests";
    }

    @PostMapping("/{id}/accept")
    public String accept(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id, RedirectAttributes redirect) {
        run(redirect, "Booking accepted.",
                () -> bookingService.confirmBooking(id, currentUser.getUserId()));
        return "redirect:/bookings/requests";
    }

    @PostMapping("/{id}/reject")
    public String reject(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id, RedirectAttributes redirect) {
        run(redirect, "Booking rejected.",
                () -> bookingService.rejectBooking(id, currentUser.getUserId()));
        return "redirect:/bookings/requests";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id, RedirectAttributes redirect) {
        run(redirect, "Booking cancelled.",
                () -> bookingService.cancelBooking(id, currentUser.getUserId()));
        return "redirect:/bookings/my-bookings";
    }

    @PostMapping("/rides/{rideId}/complete")
    public String complete(@AuthenticationPrincipal CustomUserDetails currentUser,
                           @PathVariable("rideId") Long rideId, RedirectAttributes redirect) {
        run(redirect, "Ride marked as completed.",
                () -> bookingService.completeRide(rideId, currentUser.getUserId()));
        return "redirect:/bookings/requests";
    }

    private void run(RedirectAttributes redirect, String success, Runnable action) {
        try {
            action.run();
            redirect.addFlashAttribute("successMessage", success);
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
    }
}