package com.carpool.carpool.controller;

import com.carpool.carpool.dto.vehicle.VehicleRequest;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.DuplicateResourceException;
import com.carpool.carpool.security.CustomUserDetails;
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
@RequestMapping("/driver/vehicles")
public class DriverVehicleController {

    private final VehicleService vehicleService;

    public DriverVehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @ModelAttribute("vehicleTypes")
    public List<String> vehicleTypes() {
        return VehicleService.VEHICLE_TYPES;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("vehicles", vehicleService.getVehiclesByOwner(currentUser.getUserId()));
        return "driver/vehicles";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("vehicleRequest", new VehicleRequest());
        return "driver/add-vehicle";
    }

    @PostMapping
    public String add(@AuthenticationPrincipal CustomUserDetails currentUser,
                      @Valid @ModelAttribute("vehicleRequest") VehicleRequest request,
                      BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                vehicleService.addVehicle(currentUser.getUserId(), request);
                redirectAttributes.addFlashAttribute("successMessage", "Vehicle added successfully.");
                return "redirect:/driver/vehicles";
            } catch (DuplicateResourceException ex) {
                bindingResult.rejectValue("vehicleNumber", "duplicate", ex.getMessage());
            }
        }
        return "driver/add-vehicle";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@AuthenticationPrincipal CustomUserDetails currentUser,
                               @PathVariable("id") Long id, Model model) {
        model.addAttribute("vehicleRequest", vehicleService.getVehicleForEdit(id, currentUser.getUserId()));
        model.addAttribute("vehicleId", id);
        return "driver/edit-vehicle";
    }

    @PostMapping("/{id}/update")
    public String update(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id,
                         @Valid @ModelAttribute("vehicleRequest") VehicleRequest request,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                vehicleService.updateVehicle(id, currentUser.getUserId(), request);
                redirectAttributes.addFlashAttribute("successMessage", "Vehicle updated successfully.");
                return "redirect:/driver/vehicles";
            } catch (DuplicateResourceException ex) {
                bindingResult.rejectValue("vehicleNumber", "duplicate", ex.getMessage());
            } catch (BusinessRuleException ex) {
                bindingResult.rejectValue("seatingCapacity", "business", ex.getMessage());
            }
        }
        model.addAttribute("vehicleId", id);
        return "driver/edit-vehicle";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            vehicleService.deleteVehicle(id, currentUser.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Vehicle deleted.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/driver/vehicles";
    }
}