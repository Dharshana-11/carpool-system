package com.carpool.carpool.controller;

import com.carpool.carpool.dto.user.ChangePasswordRequest;
import com.carpool.carpool.dto.user.ProfileResponse;
import com.carpool.carpool.dto.user.ProfileUpdateRequest;
import com.carpool.carpool.exception.BusinessRuleException;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    // ----- View profile -----

    @GetMapping
    public String viewProfile(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("profile", userService.getUserProfile(currentUser.getUserId()));
        return "profile/profile";
    }

    // ----- Edit profile -----

    @GetMapping("/edit")
    public String showEditForm(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        ProfileResponse profile = userService.getUserProfile(currentUser.getUserId());

        ProfileUpdateRequest form = new ProfileUpdateRequest();
        form.setFullName(profile.getFullName());
        form.setPhone(profile.getPhone());

        model.addAttribute("profile", profile);            // for the read-only email
        model.addAttribute("profileUpdateRequest", form);  // for the editable fields
        return "profile/edit-profile";
    }

    @PostMapping("/update")
    public String updateProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @ModelAttribute("profileUpdateRequest") ProfileUpdateRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long userId = currentUser.getUserId();   // from the session, never from the form

        if (!bindingResult.hasErrors()) {
            try {
                userService.updateProfile(userId, request);
                redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
                return "redirect:/profile";
            } catch (DuplicateResourceException ex) {
                bindingResult.rejectValue("phone", "duplicate", ex.getMessage());
            }
        }

        model.addAttribute("profile", userService.getUserProfile(userId));
        return "profile/edit-profile";
    }

    // ----- Change password -----

    @GetMapping("/password")
    public String showPasswordForm(Model model) {
        model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        return "profile/change-password";
    }

    @PostMapping("/password")
    public String changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (!bindingResult.hasFieldErrors("newPassword")
                && !bindingResult.hasFieldErrors("confirmNewPassword")
                && !request.getNewPassword().equals(request.getConfirmNewPassword())) {
            bindingResult.rejectValue("confirmNewPassword", "mismatch", "Passwords do not match");
        }

        if (!bindingResult.hasErrors()) {
            try {
                userService.changePassword(currentUser.getUserId(), request);
                redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully.");
                return "redirect:/profile";
            } catch (BusinessRuleException ex) {
                bindingResult.rejectValue(ex.getField(), "invalid", ex.getMessage());
            }
        }

        return "profile/change-password";
    }
}