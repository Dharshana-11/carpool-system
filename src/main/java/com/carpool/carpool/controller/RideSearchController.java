
package com.carpool.carpool.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.carpool.carpool.dto.ride.RideSearchDTO;
import com.carpool.carpool.entity.Ride;
import com.carpool.carpool.service.RideSearchService;

@Controller
@RequestMapping("/rides")
public class RideSearchController {

    private final RideSearchService rideSearchService;

    public RideSearchController(
            RideSearchService rideSearchService) {
        this.rideSearchService = rideSearchService;
    }

    // Display ride search page
    @GetMapping("/search")
    public String showSearchPage(Model model) {

        model.addAttribute("searchDTO", new RideSearchDTO());

        return "rides/search";
    }

    // Process ride search
    @GetMapping("/results")
    public String searchRides(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate departureDate,
            @RequestParam Integer seatsRequired,
            Model model) {

        RideSearchDTO searchDTO = new RideSearchDTO();

        searchDTO.setSource(source);
        searchDTO.setDestination(destination);
        searchDTO.setDepartureDate(departureDate);
        searchDTO.setSeatsRequired(seatsRequired);

        try {
            List<Ride> rides =
                    rideSearchService.searchRides(searchDTO);

            model.addAttribute("rides", rides);
            model.addAttribute("searchDTO", searchDTO);

            return "rides/results";

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("searchDTO", searchDTO);

            return "rides/search";
        }
    }

    // Display individual ride details
@GetMapping("/details/{rideId}")
public String showRideDetails(
        @PathVariable Long rideId,
        Model model) {

    try {
        Ride ride = rideSearchService.getRideById(rideId);

        model.addAttribute("ride", ride);

        return "rides/details";

    } catch (IllegalArgumentException e) {

        model.addAttribute("errorMessage", e.getMessage());

        return "rides/search";
    }
}
}
