package com.carpool.carpool.controller;

import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/driver")
public class DriverController {

    private final DashboardService dashboardService;

    public DriverController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String root() {
        return "redirect:/driver/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("dashboard", dashboardService.getDashboard(currentUser.getUserId()));
        return "driver/dashboard";
    }
}