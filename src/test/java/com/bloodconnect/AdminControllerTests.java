package com.bloodconnect;

import com.bloodconnect.controller.AdminController;
import com.bloodconnect.entity.*;
import com.bloodconnect.security.CustomUserDetailsService;
import com.bloodconnect.service.BloodRequestService;
import com.bloodconnect.service.DonationRecordService;
import com.bloodconnect.service.DonorService;
import com.bloodconnect.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class AdminControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private DonorService donorService;

    @MockitoBean
    private BloodRequestService bloodRequestService;

    @MockitoBean
    private DonationRecordService donationRecordService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDonors_withDonors_rendersList() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setPhone("9876543210");
        user.setRole(Role.DONOR);

        DonorProfile profile = new DonorProfile();
        profile.setId(10L);
        profile.setUser(user);
        profile.setBloodGroup(BloodGroup.O_POSITIVE);
        profile.setCity("Chennai");
        profile.setAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE);
        profile.setTotalDonations(2);
        profile.setLastDonationDate(LocalDate.of(2026, 10, 1));

        when(donorService.searchAdminDonors(null, null, null)).thenReturn(List.of(profile));
        when(donationRecordService.countCompletedByDonorId(10L)).thenReturn(2L);
        when(bloodRequestService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/donors"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/donors"))
                .andExpect(content().string(containsString("John Doe")))
                .andExpect(content().string(containsString("O+")))
                .andExpect(content().string(containsString("AVAILABLE")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDonors_emptyList_rendersFriendlyMessage() throws Exception {
        when(donorService.searchAdminDonors(null, null, null)).thenReturn(List.of());
        when(bloodRequestService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/donors"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/donors"))
                .andExpect(content().string(containsString("No donor profiles found")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDonorDetails_rendersDetailsAndHistory() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Jane Smith");
        user.setEmail("jane@example.com");
        user.setPhone("9123456789");

        DonorProfile profile = new DonorProfile();
        profile.setId(20L);
        profile.setUser(user);
        profile.setBloodGroup(BloodGroup.A_POSITIVE);
        profile.setCity("Bengaluru");
        profile.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);

        when(donorService.findById(20L)).thenReturn(profile);
        when(donationRecordService.findByDonorId(20L)).thenReturn(List.of());
        when(donationRecordService.countCompletedByDonorId(20L)).thenReturn(1L);
        when(bloodRequestService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/donors/20"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/donor-details"))
                .andExpect(content().string(containsString("Jane Smith")))
                .andExpect(content().string(containsString("RESERVED")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDashboard_rendersDonorAndDonationStats() throws Exception {
        when(donorService.countTotal()).thenReturn(10L);
        when(donorService.countByAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE)).thenReturn(6L);
        when(donorService.countByAvailabilityStatus(DonorAvailabilityStatus.RESERVED)).thenReturn(2L);
        when(donorService.countByAvailabilityStatus(DonorAvailabilityStatus.UNAVAILABLE)).thenReturn(2L);
        when(donationRecordService.countTotalCompleted()).thenReturn(15L);
        when(userService.countByRole(Role.RECIPIENT)).thenReturn(4L);
        when(bloodRequestService.countAll()).thenReturn(8L);
        when(bloodRequestService.countByStatus(RequestStatus.PENDING)).thenReturn(3L);
        when(bloodRequestService.countByStatus(RequestStatus.FULFILLED)).thenReturn(5L);
        when(bloodRequestService.findRecent()).thenReturn(List.of());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(containsString("Reserved Donors")))
                .andExpect(content().string(containsString("Unavailable Donors")))
                .andExpect(content().string(containsString("Completed Donations")));
    }
}
