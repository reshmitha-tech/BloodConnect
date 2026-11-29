package com.bloodconnect;

import com.bloodconnect.entity.*;
import com.bloodconnect.repository.BloodRequestRepository;
import com.bloodconnect.repository.DonorProfileRepository;
import com.bloodconnect.repository.UserRepository;
import com.bloodconnect.service.DonorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonorSearchTests {

    @Mock
    private DonorProfileRepository donorProfileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BloodRequestRepository bloodRequestRepository;

    @InjectMocks
    private DonorServiceImpl donorService;

    @Test
    void searchEligibleDonors_withBloodGroupAndCity() {
        DonorProfile profile = new DonorProfile();
        profile.setId(1L);
        profile.setBloodGroup(BloodGroup.O_POSITIVE);
        profile.setCity("Mumbai");
        profile.setAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE);

        when(donorProfileRepository.findEligibleDonors(BloodGroup.O_POSITIVE, "Mumbai"))
                .thenReturn(List.of(profile));

        List<DonorProfile> results = donorService.searchEligibleDonors("O+", "Mumbai");
        assertEquals(1, results.size());
        assertEquals(BloodGroup.O_POSITIVE, results.get(0).getBloodGroup());
    }

    @Test
    void searchEligibleDonors_withNoFilters_passesNulls() {
        when(donorProfileRepository.findEligibleDonors(null, null))
                .thenReturn(List.of(new DonorProfile(), new DonorProfile()));

        List<DonorProfile> results = donorService.searchEligibleDonors(null, "");
        assertEquals(2, results.size());
    }

    @Test
    void searchDonors_withAvailabilityFilter() {
        when(donorProfileRepository.findWithFilters(BloodGroup.A_POSITIVE, DonorAvailabilityStatus.RESERVED, "Delhi"))
                .thenReturn(List.of(new DonorProfile()));

        List<DonorProfile> results = donorService.searchDonors("A+", "RESERVED", " Delhi ");
        assertEquals(1, results.size());
    }

    @Test
    void searchDonors_withInvalidFilterValues_handlesGracefully() {
        when(donorProfileRepository.findWithFilters(null, null, null))
                .thenReturn(List.of());

        List<DonorProfile> results = donorService.searchDonors("INVALID_BG", "INVALID_STATUS", "   ");
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
}
