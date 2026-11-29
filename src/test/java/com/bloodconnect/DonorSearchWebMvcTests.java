package com.bloodconnect;

import com.bloodconnect.config.SecurityConfig;
import com.bloodconnect.controller.DonorController;
import com.bloodconnect.controller.RecipientController;
import com.bloodconnect.controller.SearchController;
import com.bloodconnect.entity.*;
import com.bloodconnect.security.CustomUserDetailsService;
import com.bloodconnect.service.BloodRequestService;
import com.bloodconnect.service.DonationRecordService;
import com.bloodconnect.service.DonorService;
import com.bloodconnect.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {SearchController.class, RecipientController.class, DonorController.class})
@Import(SecurityConfig.class)
class DonorSearchWebMvcTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DonorService donorService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private BloodRequestService bloodRequestService;

    @MockitoBean
    private DonationRecordService donationRecordService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void publicSearch_returnsEligibleDonors() throws Exception {
        User user = new User();
        user.setName("Donor Alpha");
        user.setPhone("9988776655");

        DonorProfile profile = new DonorProfile();
        profile.setId(1L);
        profile.setUser(user);
        profile.setBloodGroup(BloodGroup.B_POSITIVE);
        profile.setCity("Vijayawada");
        profile.setAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE);
        profile.setConsentToShare(true);

        when(donorService.searchEligibleDonors("B+", "Vijayawada"))
                .thenReturn(List.of(profile));

        mockMvc.perform(get("/search/donors")
                        .param("bloodGroup", "B+")
                        .param("city", "Vijayawada"))
                .andExpect(status().isOk())
                .andExpect(view().name("search"))
                .andExpect(content().string(containsString("Donor Alpha")))
                .andExpect(content().string(containsString("B+")))
                .andExpect(content().string(containsString("Vijayawada")));
    }

    @Test
    @WithMockUser(roles = "RECIPIENT")
    void recipientSearch_returnsRecipientSearchView() throws Exception {
        User user = new User();
        user.setName("Available Donor");

        DonorProfile profile = new DonorProfile();
        profile.setId(2L);
        profile.setUser(user);
        profile.setBloodGroup(BloodGroup.O_NEGATIVE);
        profile.setCity("Guntur");
        profile.setAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE);

        when(donorService.searchEligibleDonors(null, null))
                .thenReturn(List.of(profile));

        mockMvc.perform(get("/recipient/search"))
                .andExpect(status().isOk())
                .andExpect(view().name("recipient/search"))
                .andExpect(content().string(containsString("Available Donor")))
                .andExpect(content().string(containsString("O-")))
                .andExpect(content().string(containsString("Request Blood")));
    }

    @Test
    @WithMockUser(roles = "DONOR")
    void donorSearch_returnsDonorSearchViewWithAvailability() throws Exception {
        User user = new User();
        user.setName("Peer Donor");

        DonorProfile profile = new DonorProfile();
        profile.setId(3L);
        profile.setUser(user);
        profile.setBloodGroup(BloodGroup.AB_POSITIVE);
        profile.setCity("Hyderabad");
        profile.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);

        when(donorService.searchDonors(null, null, null))
                .thenReturn(List.of(profile));

        mockMvc.perform(get("/donor/search"))
                .andExpect(status().isOk())
                .andExpect(view().name("donor/search"))
                .andExpect(content().string(containsString("Peer Donor")))
                .andExpect(content().string(containsString("AB+")))
                .andExpect(content().string(containsString("RESERVED")));
    }
}
