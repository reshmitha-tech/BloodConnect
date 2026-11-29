package com.bloodconnect.controller;

import com.bloodconnect.entity.*;
import com.bloodconnect.service.BloodRequestService;
import com.bloodconnect.service.DonationRecordService;
import com.bloodconnect.service.DonorService;
import com.bloodconnect.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final DonorService donorService;
    private final BloodRequestService bloodRequestService;
    private final DonationRecordService donationRecordService;

    public AdminController(UserService userService,
                           DonorService donorService,
                           BloodRequestService bloodRequestService,
                           DonationRecordService donationRecordService) {
        this.userService = userService;
        this.donorService = donorService;
        this.bloodRequestService = bloodRequestService;
        this.donationRecordService = donationRecordService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalDonors", donorService.countTotal());
        model.addAttribute("availableDonors", donorService.countByAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE));
        model.addAttribute("reservedDonors", donorService.countByAvailabilityStatus(DonorAvailabilityStatus.RESERVED));
        model.addAttribute("unavailableDonors", donorService.countByAvailabilityStatus(DonorAvailabilityStatus.UNAVAILABLE));
        model.addAttribute("totalCompletedDonations", donationRecordService.countTotalCompleted());
        model.addAttribute("totalRecipients", userService.countByRole(Role.RECIPIENT));
        model.addAttribute("totalRequests", bloodRequestService.countAll());
        model.addAttribute("pendingRequests", bloodRequestService.countByStatus(RequestStatus.PENDING));
        model.addAttribute("fulfilledRequests", bloodRequestService.countByStatus(RequestStatus.FULFILLED));
        model.addAttribute("recentRequests", bloodRequestService.findRecent());
        return "admin/dashboard";
    }

    @GetMapping("/donors")
    public String listDonors(@RequestParam(required = false) String bloodGroup,
                             @RequestParam(required = false) String status,
                             @RequestParam(required = false) String city,
                             Model model) {
        List<DonorProfile> donors = donorService.searchAdminDonors(bloodGroup, status, city);
        Map<Long, Long> donationCounts = new HashMap<>();
        for (DonorProfile d : donors) {
            donationCounts.put(d.getId(), donationRecordService.countCompletedByDonorId(d.getId()));
        }

        List<BloodRequest> activeRequests = bloodRequestService.findAll().stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING || r.getStatus() == RequestStatus.ACCEPTED)
                .collect(Collectors.toList());

        model.addAttribute("donors", donors);
        model.addAttribute("donationCounts", donationCounts);
        model.addAttribute("activeRequests", activeRequests);
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("availabilityStatuses", DonorAvailabilityStatus.values());
        model.addAttribute("selectedBloodGroup", bloodGroup);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCity", city);
        return "admin/donors";
    }

    @GetMapping("/donors/{id}")
    public String donorDetails(@PathVariable Long id, Model model) {
        DonorProfile donor = donorService.findById(id);
        List<DonationRecord> history = donationRecordService.findByDonorId(id);
        long completedCount = donationRecordService.countCompletedByDonorId(id);
        List<BloodRequest> activeRequests = bloodRequestService.findAll().stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING || r.getStatus() == RequestStatus.ACCEPTED)
                .collect(Collectors.toList());

        model.addAttribute("donor", donor);
        model.addAttribute("history", history);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("activeRequests", activeRequests);
        return "admin/donor-details";
    }

    @GetMapping("/donors/{id}/history")
    public String donorHistory(@PathVariable Long id, Model model) {
        DonorProfile donor = donorService.findById(id);
        List<DonationRecord> history = donationRecordService.findByDonorId(id);
        long completedCount = donationRecordService.countCompletedByDonorId(id);

        model.addAttribute("donor", donor);
        model.addAttribute("history", history);
        model.addAttribute("completedCount", completedCount);
        return "admin/donor-history";
    }

    @PostMapping("/donors/{id}/record-donation")
    public String recordDonation(@PathVariable Long id,
                                 @RequestParam(required = false) Long requestId,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate donationDate,
                                 @RequestParam(defaultValue = "1") int units,
                                 @RequestParam(required = false) String recipientName,
                                 @RequestParam(required = false) String notes,
                                 @RequestParam(required = false) String redirectTo,
                                 RedirectAttributes redirectAttributes) {
        try {
            donationRecordService.recordDonation(id, requestId, donationDate, units, recipientName, notes);
            redirectAttributes.addFlashAttribute("successMessage", "Completed blood donation recorded successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return (redirectTo != null && !redirectTo.isBlank()) ? "redirect:" + redirectTo : "redirect:/admin/donors";
    }

    @PostMapping("/donations/{recordId}/cancel")
    public String cancelDonation(@PathVariable Long recordId,
                                 @RequestParam Long donorId,
                                 RedirectAttributes redirectAttributes) {
        try {
            donationRecordService.cancelDonation(recordId);
            redirectAttributes.addFlashAttribute("successMessage", "Donation record cancelled and donor count recalculated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/donors/" + donorId + "/history";
    }

    @PostMapping("/donors/{id}/availability")
    public String changeAvailability(@PathVariable Long id,
                                     @RequestParam String status,
                                     @RequestParam(required = false) String redirectTo,
                                     RedirectAttributes redirectAttributes) {
        try {
            DonorAvailabilityStatus target = DonorAvailabilityStatus.valueOf(status.trim().toUpperCase());
            donorService.changeAvailability(id, target);
            redirectAttributes.addFlashAttribute("successMessage", "Donor availability updated to " + target + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return (redirectTo != null && !redirectTo.isBlank()) ? "redirect:" + redirectTo : "redirect:/admin/donors";
    }

    @PostMapping("/donors/{id}/assign")
    public String assignDonor(@PathVariable Long id,
                              @RequestParam Long requestId,
                              @RequestParam(required = false) String redirectTo,
                              RedirectAttributes redirectAttributes) {
        try {
            donorService.assignToRequest(id, requestId);
            redirectAttributes.addFlashAttribute("successMessage", "Donor reserved and assigned to blood request #" + requestId + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return (redirectTo != null && !redirectTo.isBlank()) ? "redirect:" + redirectTo : "redirect:/admin/donors";
    }

    @PostMapping("/donors/{id}/cancel-assignment")
    public String cancelAssignment(@PathVariable Long id,
                                   @RequestParam(required = false) String redirectTo,
                                   RedirectAttributes redirectAttributes) {
        try {
            donorService.cancelAssignment(id);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment cancelled. Donor is now AVAILABLE.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return (redirectTo != null && !redirectTo.isBlank()) ? "redirect:" + redirectTo : "redirect:/admin/donors";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @GetMapping("/requests")
    public String listRequests(Model model) {
        model.addAttribute("requests", bloodRequestService.findAll());
        model.addAttribute("statuses", RequestStatus.values());
        return "admin/requests";
    }

    @PostMapping("/request/{id}/status")
    public String updateRequestStatus(@PathVariable Long id,
                                      @RequestParam String status,
                                      RedirectAttributes redirectAttributes) {
        try {
            bloodRequestService.updateStatus(id, RequestStatus.valueOf(status.toUpperCase()));
            redirectAttributes.addFlashAttribute("successMessage", "Request status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/requests";
    }

    @PostMapping("/user/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id);
            user.setEnabled(!user.isEnabled());
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "User status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/user/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
