package com.carpool.carpool.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.carpool.carpool.dto.payment.PaymentResponse;
import com.carpool.carpool.enums.PaymentMethod;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.PaymentService;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public String history(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("payments", paymentService.getPaymentsByPassenger(currentUser.getUserId()));
        return "bookings/payment";
    }

    @GetMapping("/{bookingId}")
    public String show(@AuthenticationPrincipal CustomUserDetails currentUser,
                       @PathVariable("bookingId") Long bookingId, Model model) {
        model.addAttribute("payment",
                paymentService.getPaymentForPassenger(bookingId, currentUser.getUserId()));
        model.addAttribute("methods", PaymentMethod.values());
        return "bookings/payment";
    }

    @PostMapping("/{bookingId}")
    public String pay(@AuthenticationPrincipal CustomUserDetails currentUser,
                      @PathVariable("bookingId") Long bookingId,
                      @RequestParam(name = "paymentMethod", required = false) String paymentMethod,
                      @RequestParam(name = "outcome", defaultValue = "success") String outcome,
                      RedirectAttributes redirect) {
        try {
            PaymentResponse result = paymentService.processSimulatedPayment(
                    bookingId, currentUser.getUserId(), paymentMethod, "success".equals(outcome));
            if ("PAID".equals(result.getStatus())) {
                redirect.addFlashAttribute("successMessage", "Simulated payment successful.");
            } else {
                redirect.addFlashAttribute("errorMessage", "Simulated payment failed. You can try again.");
            }
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/payments/" + bookingId;
    }
}