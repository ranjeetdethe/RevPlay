package org.revplay.project.revplay.controller;

import org.revplay.project.revplay.model.User;
import org.revplay.project.revplay.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String viewProfile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findUserByUsername(auth.getName());
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findUserByUsername(auth.getName());
        // Map to DTO or use Entity directly (safer to use DTO but Entity is ok for
        // simple cases)
        // For simplicity using Entity here but should be careful with password
        model.addAttribute("user", user);
        return "profile-edit";
    }

    // Post mapping implementation requires updating UserService specific method
    // which isn't there yet.
    // I'll leave it as a placeholder or implement update logic in Service.
}
