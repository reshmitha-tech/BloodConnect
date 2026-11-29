package com.bloodconnect.service;

import com.bloodconnect.dto.DonorProfileDto;
import com.bloodconnect.entity.DonorAvailabilityStatus;
import com.bloodconnect.entity.DonorProfile;

import java.util.List;

public interface DonorService {
    DonorProfile createOrUpdateProfile(Long userId, DonorProfileDto dto);
    DonorProfile findById(Long donorId);
    DonorProfile findByUserId(Long userId);
    List<DonorProfile> searchDonors(String bloodGroup, String city);
    List<DonorProfile> searchDonors(String bloodGroup, String status, String city);
    List<DonorProfile> searchEligibleDonors(String bloodGroup, String city);
    List<DonorProfile> searchAdminDonors(String bloodGroup, String status, String city);
    List<DonorProfile> findAvailableDonors();
    List<DonorProfile> findAll();
    void toggleAvailability(Long userId);
    void changeAvailability(Long donorId, DonorAvailabilityStatus newStatus);
    void assignToRequest(Long donorId, Long requestId);
    void cancelAssignment(Long donorId);
    long countAvailable();
    long countByAvailabilityStatus(DonorAvailabilityStatus status);
    long countTotal();
}
