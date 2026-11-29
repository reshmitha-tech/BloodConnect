package com.bloodconnect.controller;

import com.bloodconnect.entity.BloodGroup;
import com.bloodconnect.entity.DonorProfile;
import com.bloodconnect.service.DonorService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SearchController {

    private final DonorService donorService;

    public SearchController(DonorService donorService) {
        this.donorService = donorService;
    }

    @GetMapping("/search/donors")
    public String searchDonors(@RequestParam(required = false) String bloodGroup,
                               @RequestParam(required = false) String city,
                               Authentication authentication,
                               Model model) {
        // If logged in as donor or recipient, route to their tailored search experience
        if (authentication != null && authentication.isAuthenticated()) {
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_DONOR"))) {
                return "redirect:/donor/search" + buildQueryString(bloodGroup, city);
            } else if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_RECIPIENT"))) {
                return "redirect:/recipient/search" + buildQueryString(bloodGroup, city);
            }
        }

        // Public / guest view: shows eligible donors directly from MySQL
        List<DonorProfile> donors = donorService.searchEligibleDonors(bloodGroup, city);

        model.addAttribute("donors", donors);
        model.addAttribute("selectedBloodGroup", bloodGroup);
        model.addAttribute("selectedCity", city);
        model.addAttribute("bloodGroups", BloodGroup.values());
        return "search";
    }

    private String buildQueryString(String bloodGroup, String city) {
        StringBuilder sb = new StringBuilder();
        boolean hasBg = bloodGroup != null && !bloodGroup.isBlank();
        boolean hasCity = city != null && !city.isBlank();
        if (hasBg || hasCity) {
            sb.append("?");
            if (hasBg) {
                sb.append("bloodGroup=").append(bloodGroup);
            }
            if (hasCity) {
                if (hasBg) sb.append("&");
                sb.append("city=").append(city);
            }
        }
        return sb.toString();
    }
}
