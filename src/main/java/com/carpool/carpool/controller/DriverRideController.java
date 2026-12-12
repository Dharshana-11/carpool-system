package com.carpool.carpool.controller;

import com.carpool.carpool.dto.ride.RideCreateRequest;
import com.carpool.carpool.dto.vehicle.VehicleResponse;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.RideService;
import com.carpool.carpool.service.VehicleService;
import jakarta.validation.Valid;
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

import java.util.List;

@Controller
@RequestMapping("/driver/rides")
public class DriverRideController {

    private final RideService rideService;
    private final VehicleService vehicleService;

    public DriverRideController(RideService rideService, VehicleService vehicleService) {
        this.rideService = rideService;
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("rides", rideService.getRidesByDriver(currentUser.getUserId()));
        return "driver/rides";
    }

    // ----- Publish -----

    @GetMapping("/new")
    public String showPublishForm(@AuthenticationPrincipal CustomUserDetails currentUser,
                                  Model model, RedirectAttributes redirectAttributes) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByOwner(currentUser.getUserId());
        if (vehicles.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Add a vehicle before publishing a ride.");
            return "redirect:/driver/vehicles/new";
        }
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("rideCreateRequest", new RideCreateRequest());
        return "driver/add-ride";
    }

    @PostMapping
    public String publish(@AuthenticationPrincipal CustomUserDetails currentUser,
                          @Valid @ModelAttribute("rideCreateRequest") RideCreateRequest request,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        Long userId = currentUser.getUserId();
        if (!bindingResult.hasErrors()) {
            try {
                rideService.publishRide(userId, request);
                redirectAttributes.addFlashAttribute("successMessage", "Ride published successfully.");
                return "redirect:/driver/rides";
            } catch (BusinessRuleException ex) {
                addBusinessError(bindingResult, model, ex);
            }
        }
        model.addAttribute("vehicles", vehicleService.getVehiclesByOwner(userId));
        return "driver/add-ride";
    }

    // ----- Edit -----

    @GetMapping("/{id}/edit")
    public String showEditForm(@AuthenticationPrincipal CustomUserDetails currentUser,
                               @PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Long userId = currentUser.getUserId();
        try {
            model.addAttribute("rideCreateRequest", rideService.getRideForEdit(id, userId));
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/driver/rides";
        }
        model.addAttribute("vehicles", vehicleService.getVehiclesByOwner(userId));
        model.addAttribute("rideId", id);
        return "driver/edit-ride";
    }

    @PostMapping("/{id}/update")
    public String update(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id,
                         @Valid @ModelAttribute("rideCreateRequest") RideCreateRequest request,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        Long userId = currentUser.getUserId();
        if (!bindingResult.hasErrors()) {
            try {
                rideService.updateRide(id, userId, request);
                redirectAttributes.addFlashAttribute("successMessage", "Ride updated successfully.");
                return "redirect:/driver/rides";
            } catch (BusinessRuleException ex) {
                addBusinessError(bindingResult, model, ex);
            }
        }
        model.addAttribute("vehicles", vehicleService.getVehiclesByOwner(userId));
        model.addAttribute("rideId", id);
        return "driver/edit-ride";
    }

    // ----- Cancel -----

    @PostMapping("/{id}/cancel")
    public String cancel(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            rideService.cancelRide(id, currentUser.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Ride cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/driver/rides";
    }

    // A rule tied to a form field is shown beside that field; otherwise as a banner.
    private void addBusinessError(BindingResult bindingResult, Model model, BusinessRuleException ex) {
        if (ex.getField() != null) {
            bindingResult.rejectValue(ex.getField(), "business", ex.getMessage());
        } else {
            model.addAttribute("errorMessage", ex.getMessage());
        }
    }
}