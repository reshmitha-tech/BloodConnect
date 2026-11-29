package com.bloodconnect.controller;

import com.bloodconnect.dto.UserRegistrationDto;
import com.bloodconnect.entity.BloodGroup;
import com.bloodconnect.entity.RequestStatus;
import com.bloodconnect.service.BloodRequestService;
import com.bloodconnect.service.DonorService;
import com.bloodconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {

    private final UserService userService;
    private final DonorService donorService;
    private final BloodRequestService bloodRequestService;

    public HomeController(UserService userService, DonorService donorService, BloodRequestService bloodRequestService) {
        this.userService = userService;
        this.donorService = donorService;
        this.bloodRequestService = bloodRequestService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("totalDonors", donorService.countTotal());
        model.addAttribute("availableDonors", donorService.countAvailable());
        model.addAttribute("totalRequests", bloodRequestService.countAll());
        model.addAttribute("fulfilledRequests", bloodRequestService.countByStatus(RequestStatus.FULFILLED));
        model.addAttribute("bloodGroups", BloodGroup.values());
        return "home";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("user") UserRegistrationDto registrationDto,
                                      BindingResult result,
                                      Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerUser(registrationDto);
        } catch (Exception e) {
            model.addAttribute("registrationError", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_DONOR"))) {
            return "redirect:/donor/dashboard";
        } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_RECIPIENT"))) {
            return "redirect:/recipient/dashboard";
        }
        return "redirect:/home";
    }
}
