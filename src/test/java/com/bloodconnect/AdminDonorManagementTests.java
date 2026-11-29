package com.bloodconnect;

import com.bloodconnect.entity.*;
import com.bloodconnect.repository.BloodRequestRepository;
import com.bloodconnect.repository.DonationRecordRepository;
import com.bloodconnect.repository.DonorProfileRepository;
import com.bloodconnect.repository.UserRepository;
import com.bloodconnect.service.DonationRecordServiceImpl;
import com.bloodconnect.service.DonorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminDonorManagementTests {

    @Mock
    private DonationRecordRepository donationRecordRepository;

    @Mock
    private DonorProfileRepository donorProfileRepository;

    @Mock
    private BloodRequestRepository bloodRequestRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DonationRecordServiceImpl donationRecordService;

    @InjectMocks
    private DonorServiceImpl donorService;

    @Test
    void recordDonation_updatesCountAndFulfillsAssignedRequest() {
        DonorProfile donor = new DonorProfile();
        donor.setId(1L);
        donor.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);

        BloodRequest request = new BloodRequest();
        request.setId(5L);
        request.setPatientName("Patient A");
        request.setStatus(RequestStatus.ACCEPTED);
        donor.setAssignedRequest(request);

        LocalDate today = LocalDate.now();
        DonationRecord savedRecord = new DonationRecord();
        savedRecord.setId(100L);
        savedRecord.setDonor(donor);
        savedRecord.setBloodRequest(request);
        savedRecord.setDonationDate(today);
        savedRecord.setUnitsDonated(1);
        savedRecord.setStatus(DonationStatus.COMPLETED);

        when(donorProfileRepository.findById(1L)).thenReturn(Optional.of(donor));
        when(bloodRequestRepository.findById(5L)).thenReturn(Optional.of(request));
        when(donationRecordRepository.existsByDonorIdAndBloodRequestIdAndStatus(1L, 5L, DonationStatus.COMPLETED)).thenReturn(false);
        when(donationRecordRepository.existsByDonorIdAndDonationDateAndStatus(1L, today, DonationStatus.COMPLETED)).thenReturn(false);
        when(donationRecordRepository.save(any(DonationRecord.class))).thenReturn(savedRecord);
        when(donationRecordRepository.findByDonorIdOrderByDonationDateDescIdDesc(1L)).thenReturn(List.of(savedRecord));

        DonationRecord result = donationRecordService.recordDonation(1L, 5L, today, 1, null, "Smooth");

        assertEquals(DonationStatus.COMPLETED, result.getStatus());
        assertEquals(RequestStatus.FULFILLED, request.getStatus());
        assertNull(donor.getAssignedRequest());
        assertEquals(DonorAvailabilityStatus.UNAVAILABLE, donor.getAvailabilityStatus());
        assertEquals(1, donor.getTotalDonations());
        assertEquals(today, donor.getLastDonationDate());
    }

    @Test
    void recordDonation_duplicateRequestThrows() {
        DonorProfile donor = new DonorProfile();
        donor.setId(1L);
        BloodRequest request = new BloodRequest();
        request.setId(5L);

        when(donorProfileRepository.findById(1L)).thenReturn(Optional.of(donor));
        when(bloodRequestRepository.findById(5L)).thenReturn(Optional.of(request));
        when(donationRecordRepository.existsByDonorIdAndBloodRequestIdAndStatus(1L, 5L, DonationStatus.COMPLETED)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> donationRecordService.recordDonation(1L, 5L, LocalDate.now(), 1, null, null));
        verify(donationRecordRepository, never()).save(any());
    }

    @Test
    void cancelDonation_excludesCancelledFromTotalCount() {
        DonorProfile donor = new DonorProfile();
        donor.setId(1L);
        donor.setTotalDonations(1);

        DonationRecord record = new DonationRecord();
        record.setId(10L);
        record.setDonor(donor);
        record.setStatus(DonationStatus.COMPLETED);
        record.setDonationDate(LocalDate.now());

        when(donationRecordRepository.findById(10L)).thenReturn(Optional.of(record));
        when(donationRecordRepository.findByDonorIdOrderByDonationDateDescIdDesc(1L)).thenReturn(List.of(record));

        donationRecordService.cancelDonation(10L);

        assertEquals(DonationStatus.CANCELLED, record.getStatus());
        assertEquals(0, donor.getTotalDonations());
        assertNull(donor.getLastDonationDate());
    }

    @Test
    void assignToRequest_preventsUnavailableOrReservedDonor() {
        DonorProfile unavailableDonor = new DonorProfile();
        unavailableDonor.setId(2L);
        unavailableDonor.setAvailabilityStatus(DonorAvailabilityStatus.UNAVAILABLE);

        when(donorProfileRepository.findById(2L)).thenReturn(Optional.of(unavailableDonor));
        assertThrows(IllegalStateException.class, () -> donorService.assignToRequest(2L, 9L));

        DonorProfile reservedDonor = new DonorProfile();
        reservedDonor.setId(3L);
        reservedDonor.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);

        when(donorProfileRepository.findById(3L)).thenReturn(Optional.of(reservedDonor));
        assertThrows(IllegalStateException.class, () -> donorService.assignToRequest(3L, 9L));
    }

    @Test
    void changeAvailability_blocksManualChangeWhenReserved() {
        DonorProfile reservedDonor = new DonorProfile();
        reservedDonor.setId(4L);
        reservedDonor.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);

        when(donorProfileRepository.findById(4L)).thenReturn(Optional.of(reservedDonor));

        assertThrows(IllegalStateException.class,
                () -> donorService.changeAvailability(4L, DonorAvailabilityStatus.AVAILABLE));
    }

    @Test
    void cancelAssignment_restoresAvailableAndPendingRequest() {
        BloodRequest request = new BloodRequest();
        request.setId(7L);
        request.setStatus(RequestStatus.ACCEPTED);

        DonorProfile donor = new DonorProfile();
        donor.setId(4L);
        donor.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);
        donor.setAssignedRequest(request);

        when(donorProfileRepository.findById(4L)).thenReturn(Optional.of(donor));

        donorService.cancelAssignment(4L);

        assertEquals(DonorAvailabilityStatus.AVAILABLE, donor.getAvailabilityStatus());
        assertNull(donor.getAssignedRequest());
        assertEquals(RequestStatus.PENDING, request.getStatus());
    }
}
