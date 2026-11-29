package com.bloodconnect.controller;

import com.bloodconnect.dto.DonorProfileDto;
import com.bloodconnect.entity.BloodGroup;
import com.bloodconnect.entity.BloodRequest;
import com.bloodconnect.entity.DonorAvailabilityStatus;
import com.bloodconnect.entity.DonorProfile;
import com.bloodconnect.entity.RequestStatus;
import com.bloodconnect.security.CustomUserDetails;
import com.bloodconnect.service.BloodRequestService;
import com.bloodconnect.service.DonationRecordService;
import com.bloodconnect.service.DonorService;
import com.bloodconnect.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/donor")
public class DonorController {

    private final UserService userService;
    private final DonorService donorService;
    private final BloodRequestService bloodRequestService;
    private final DonationRecordService donationRecordService;

    public DonorController(UserService userService, DonorService donorService,
                           BloodRequestService bloodRequestService, DonationRecordService donationRecordService) {
        this.userService = userService;
        this.donorService = donorService;
        this.bloodRequestService = bloodRequestService;
        this.donationRecordService = donationRecordService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        DonorProfile profile = donorService.findByUserId(currentUser.getId());
        List<BloodRequest> recentRequests = bloodRequestService.findRecent();

        model.addAttribute("user", currentUser.getUser());
        model.addAttribute("donorProfile", profile);
        model.addAttribute("recentRequests", recentRequests);
        model.addAttribute("bloodGroups", BloodGroup.values());
        return "donor/dashboard";
    }

    @GetMapping("/search")
    public String searchDonors(@RequestParam(required = false) String bloodGroup,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) String city,
                               @AuthenticationPrincipal CustomUserDetails currentUser,
                               Model model) {
        List<DonorProfile> donors = donorService.searchDonors(bloodGroup, status, city);

        model.addAttribute("donors", donors);
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("availabilityStatuses", DonorAvailabilityStatus.values());
        model.addAttribute("selectedBloodGroup", bloodGroup);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCity", city);
        if (currentUser != null) {
            model.addAttribute("user", currentUser.getUser());
        }
        return "donor/search";
    }

    @GetMapping("/profile")
    public String showProfile(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        DonorProfile profile = donorService.findByUserId(currentUser.getId());
        DonorProfileDto dto = new DonorProfileDto();
        if (profile != null) {
            dto.setBloodGroup(profile.getBloodGroup() != null ? profile.getBloodGroup().name() : "");
            dto.setCity(profile.getCity());
            dto.setState(profile.getState());
            dto.setAge(profile.getAge());
            dto.setWeight(profile.getWeight());
            dto.setAvailable(profile.isAvailable());
            dto.setLastDonationDate(profile.getLastDonationDate());
            dto.setMedicalNotes(profile.getMedicalNotes());
            dto.setConsentToShare(profile.isConsentToShare());
        }
        model.addAttribute("donorProfile", dto);
        model.addAttribute("user", currentUser.getUser());
        model.addAttribute("bloodGroups", BloodGroup.values());
        return "donor/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@AuthenticationPrincipal CustomUserDetails currentUser,
                              @ModelAttribute("donorProfile") DonorProfileDto dto,
                              RedirectAttributes redirectAttributes) {
        try {
            donorService.createOrUpdateProfile(currentUser.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/donor/dashboard";
    }

    @PostMapping("/toggle-availability")
    public String toggleAvailability(@AuthenticationPrincipal CustomUserDetails currentUser,
                                     RedirectAttributes redirectAttributes) {
        try {
            donorService.toggleAvailability(currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Availability status updated!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please complete your profile first.");
        }
        return "redirect:/donor/dashboard";
    }

    @GetMapping("/requests")
    public String listRequests(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        DonorProfile profile = donorService.findByUserId(currentUser.getId());
        List<BloodRequest> requests;
        if (profile != null && profile.getBloodGroup() != null) {
            requests = bloodRequestService.findByStatus(RequestStatus.PENDING).stream()
                    .filter(r -> r.getBloodGroup() == profile.getBloodGroup())
                    .collect(Collectors.toList());
        } else {
            requests = bloodRequestService.findByStatus(RequestStatus.PENDING);
        }
        model.addAttribute("requests", requests);
        model.addAttribute("donorProfile", profile);
        model.addAttribute("user", currentUser.getUser());
        return "donor/requests";
    }

    @GetMapping("/history")
    public String history(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        DonorProfile profile = donorService.findByUserId(currentUser.getId());
        model.addAttribute("user", currentUser.getUser());
        if (profile != null) {
            model.addAttribute("donations", donationRecordService.findByDonorId(profile.getId()));
        } else {
            model.addAttribute("donations", List.of());
        }
        return "donor/history";
    }
}
