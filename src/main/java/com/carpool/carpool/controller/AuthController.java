package com.carpool.carpool.controller;

import com.carpool.carpool.dto.auth.RegisterRequest;
import com.carpool.carpool.exception.DuplicateResourceException;
import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterForm(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        if (currentUser != null) {
            return "redirect:/";            // already logged in
        }
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";             // -> /WEB-INF/views/auth/register.jsp
    }

    @PostMapping("/register")
    public String processRegistration(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult) {          // must come right after the @Valid object

        // Cross-field rule that annotations can't express
        if (!bindingResult.hasFieldErrors("password")
                && !bindingResult.hasFieldErrors("confirmPassword")
                && !request.getPassword().equals(request.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";                 // redisplay the form with messages
        }

        try {
            userService.register(request);
        } catch (DuplicateResourceException ex) {
            String field = ex.getField() != null ? ex.getField() : "email";
            bindingResult.rejectValue(field, "duplicate", ex.getMessage());
            return "auth/register";
        }

        // Redirect after POST: refreshing the login page can't re-submit the form
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String showLoginForm(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser != null) {
            return "redirect:/";
        }
        return "auth/login";
    }
}