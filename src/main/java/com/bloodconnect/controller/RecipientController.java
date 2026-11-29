package com.bloodconnect.controller;

import com.bloodconnect.dto.BloodRequestDto;
import com.bloodconnect.entity.BloodGroup;
import com.bloodconnect.entity.BloodRequest;
import com.bloodconnect.entity.DonorProfile;
import com.bloodconnect.entity.UrgencyLevel;
import com.bloodconnect.security.CustomUserDetails;
import com.bloodconnect.service.BloodRequestService;
import com.bloodconnect.service.DonorService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/recipient")
public class RecipientController {

    private final BloodRequestService bloodRequestService;
    private final DonorService donorService;

    public RecipientController(BloodRequestService bloodRequestService, DonorService donorService) {
        this.bloodRequestService = bloodRequestService;
        this.donorService = donorService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        List<BloodRequest> myRequests = bloodRequestService.findByRequesterId(currentUser.getId());
        model.addAttribute("user", currentUser.getUser());
        model.addAttribute("requests", myRequests);
        model.addAttribute("totalRequests", myRequests.size());
        model.addAttribute("pendingCount", myRequests.stream().filter(r -> r.getStatus().name().equals("PENDING")).count());
        model.addAttribute("fulfilledCount", myRequests.stream().filter(r -> r.getStatus().name().equals("FULFILLED")).count());
        return "recipient/dashboard";
    }

    @GetMapping("/search")
    public String searchDonors(@RequestParam(required = false) String bloodGroup,
                               @RequestParam(required = false) String city,
                               @AuthenticationPrincipal CustomUserDetails currentUser,
                               Model model) {
        List<DonorProfile> eligibleDonors = donorService.searchEligibleDonors(bloodGroup, city);

        model.addAttribute("donors", eligibleDonors);
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("selectedBloodGroup", bloodGroup);
        model.addAttribute("selectedCity", city);
        if (currentUser != null) {
            model.addAttribute("user", currentUser.getUser());
        }
        return "recipient/search";
    }

    @GetMapping("/request/new")
    public String showRequestForm(@RequestParam(required = false) String bloodGroup,
                                  @RequestParam(required = false) String city,
                                  Model model) {
        BloodRequestDto dto = new BloodRequestDto();
        if (bloodGroup != null && !bloodGroup.isBlank()) {
            dto.setBloodGroup(bloodGroup.trim());
        }
        if (city != null && !city.isBlank()) {
            dto.setCity(city.trim());
        }

        model.addAttribute("bloodRequest", dto);
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("urgencyLevels", UrgencyLevel.values());
        return "recipient/request-form";
    }

    @PostMapping("/request/new")
    public String createRequest(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @Valid @ModelAttribute("bloodRequest") BloodRequestDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("bloodGroups", BloodGroup.values());
            model.addAttribute("urgencyLevels", UrgencyLevel.values());
            return "recipient/request-form";
        }
        try {
            bloodRequestService.createRequest(currentUser.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Blood request submitted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/recipient/dashboard";
    }

    @GetMapping("/requests")
    public String listRequests(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("requests", bloodRequestService.findByRequesterId(currentUser.getId()));
        model.addAttribute("user", currentUser.getUser());
        return "recipient/requests";
    }

    @PostMapping("/request/{id}/cancel")
    public String cancelRequest(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails currentUser,
                                RedirectAttributes redirectAttributes) {
        try {
            bloodRequestService.cancelRequest(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Request cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/recipient/requests";
    }
}
