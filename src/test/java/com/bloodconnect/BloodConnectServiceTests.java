package com.bloodconnect;

import com.bloodconnect.dto.BloodRequestDto;
import com.bloodconnect.dto.DonorProfileDto;
import com.bloodconnect.dto.UserRegistrationDto;
import com.bloodconnect.entity.*;
import com.bloodconnect.exception.DuplicateEmailException;
import com.bloodconnect.repository.BloodRequestRepository;
import com.bloodconnect.repository.DonorProfileRepository;
import com.bloodconnect.repository.UserRepository;
import com.bloodconnect.service.BloodRequestServiceImpl;
import com.bloodconnect.service.DonorServiceImpl;
import com.bloodconnect.service.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BloodConnectServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private DonorProfileRepository donorProfileRepository;

    @Mock
    private BloodRequestRepository bloodRequestRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @InjectMocks
    private DonorServiceImpl donorService;

    @InjectMocks
    private BloodRequestServiceImpl bloodRequestService;

    @Test
    void registerUser_success() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setName("Alice");
        dto.setEmail("alice@example.com");
        dto.setPassword("secret123");
        dto.setConfirmPassword("secret123");
        dto.setRole("DONOR");

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.registerUser(dto);
        assertEquals("Alice", saved.getName());
        assertEquals("encoded", saved.getPassword());
        assertEquals(Role.DONOR, saved.getRole());
    }

    @Test
    void registerUser_duplicateEmailThrows() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setEmail("dup@example.com");
        dto.setPassword("secret123");
        dto.setConfirmPassword("secret123");

        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);
        assertThrows(DuplicateEmailException.class, () -> userService.registerUser(dto));
    }

    @Test
    void createOrUpdateDonorProfile_success() {
        User user = new User();
        user.setId(1L);
        user.setName("Bob");

        DonorProfileDto dto = new DonorProfileDto();
        dto.setBloodGroup("O+");
        dto.setCity("Mumbai");
        dto.setAge(25);
        dto.setWeight(70.0);
        dto.setAvailable(true);
        dto.setConsentToShare(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(donorProfileRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(donorProfileRepository.save(any(DonorProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        DonorProfile profile = donorService.createOrUpdateProfile(1L, dto);
        assertEquals(BloodGroup.O_POSITIVE, profile.getBloodGroup());
        assertEquals("Mumbai", profile.getCity());
        assertTrue(profile.isAvailable());
        assertTrue(profile.isConsentToShare());
    }

    @Test
    void createBloodRequest_success() {
        User requester = new User();
        requester.setId(2L);

        BloodRequestDto dto = new BloodRequestDto();
        dto.setPatientName("Charlie");
        dto.setBloodGroup("A+");
        dto.setUnitsRequired(2);
        dto.setHospitalName("City Hospital");
        dto.setCity("Delhi");
        dto.setContactPhone("9999999999");
        dto.setRequiredDate(LocalDate.now().plusDays(1));
        dto.setUrgencyLevel("URGENT");

        when(userRepository.findById(2L)).thenReturn(Optional.of(requester));
        when(bloodRequestRepository.save(any(BloodRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        BloodRequest req = bloodRequestService.createRequest(2L, dto);
        assertEquals("Charlie", req.getPatientName());
        assertEquals(BloodGroup.A_POSITIVE, req.getBloodGroup());
        assertEquals(UrgencyLevel.URGENT, req.getUrgencyLevel());
        assertEquals(RequestStatus.PENDING, req.getStatus());
    }

    @Test
    void searchDonors_byBloodGroupAndCity() {
        when(donorProfileRepository.findEligibleDonors(BloodGroup.B_POSITIVE, "Pune"))
                .thenReturn(List.of(new DonorProfile()));

        List<DonorProfile> results = donorService.searchDonors("B+", "Pune");
        assertEquals(1, results.size());
    }
}
