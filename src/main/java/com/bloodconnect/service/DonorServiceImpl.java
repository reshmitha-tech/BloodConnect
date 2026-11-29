package com.bloodconnect.service;

import com.bloodconnect.dto.DonorProfileDto;
import com.bloodconnect.entity.*;
import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.repository.BloodRequestRepository;
import com.bloodconnect.repository.DonorProfileRepository;
import com.bloodconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DonorServiceImpl implements DonorService {

    private final DonorProfileRepository donorProfileRepository;
    private final UserRepository userRepository;
    private final BloodRequestRepository bloodRequestRepository;

    public DonorServiceImpl(DonorProfileRepository donorProfileRepository,
                            UserRepository userRepository,
                            BloodRequestRepository bloodRequestRepository) {
        this.donorProfileRepository = donorProfileRepository;
        this.userRepository = userRepository;
        this.bloodRequestRepository = bloodRequestRepository;
    }

    @Override
    public DonorProfile createOrUpdateProfile(Long userId, DonorProfileDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        DonorProfile profile = donorProfileRepository.findByUserId(userId)
                .orElse(new DonorProfile());

        profile.setUser(user);
        if (dto.getBloodGroup() != null && !dto.getBloodGroup().isBlank()) {
            profile.setBloodGroup(BloodGroup.fromDisplayName(dto.getBloodGroup()));
        }
        profile.setCity(dto.getCity());
        profile.setState(dto.getState());
        profile.setAge(dto.getAge());
        profile.setWeight(dto.getWeight());
        if (profile.getAvailabilityStatus() != DonorAvailabilityStatus.RESERVED) {
            profile.setAvailable(dto.isAvailable());
        }
        profile.setMedicalNotes(dto.getMedicalNotes());
        profile.setConsentToShare(dto.isConsentToShare());

        if (dto.getLastDonationDate() != null) {
            profile.setLastDonationDate(dto.getLastDonationDate());
        }

        return donorProfileRepository.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public DonorProfile findById(Long donorId) {
        return donorProfileRepository.findById(donorId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found with ID: " + donorId));
    }

    @Override
    @Transactional(readOnly = true)
    public DonorProfile findByUserId(Long userId) {
        return donorProfileRepository.findByUserId(userId).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonorProfile> searchDonors(String bloodGroup, String city) {
        return searchEligibleDonors(bloodGroup, city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonorProfile> searchDonors(String bloodGroup, String status, String city) {
        BloodGroup bg = parseBloodGroupSafely(bloodGroup);
        DonorAvailabilityStatus avStatus = parseStatusSafely(status);
        String cityClean = (city != null && !city.isBlank()) ? city.trim() : null;

        return donorProfileRepository.findWithFilters(bg, avStatus, cityClean);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonorProfile> searchEligibleDonors(String bloodGroup, String city) {
        BloodGroup bg = parseBloodGroupSafely(bloodGroup);
        String cityClean = (city != null && !city.isBlank()) ? city.trim() : null;

        return donorProfileRepository.findEligibleDonors(bg, cityClean);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonorProfile> searchAdminDonors(String bloodGroup, String status, String city) {
        return searchDonors(bloodGroup, status, city);
    }

    private BloodGroup parseBloodGroupSafely(String bloodGroup) {
        if (bloodGroup == null || bloodGroup.isBlank() || bloodGroup.equalsIgnoreCase("ALL")) {
            return null;
        }
        try {
            return BloodGroup.fromDisplayName(bloodGroup.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private DonorAvailabilityStatus parseStatusSafely(String status) {
        if (status == null || status.isBlank() || status.equalsIgnoreCase("ALL")) {
            return null;
        }
        try {
            return DonorAvailabilityStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonorProfile> findAvailableDonors() {
        return donorProfileRepository.findByAvailableTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonorProfile> findAll() {
        return donorProfileRepository.findAll();
    }

    @Override
    public void toggleAvailability(Long userId) {
        DonorProfile profile = donorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found for user: " + userId));
        if (profile.getAvailabilityStatus() == DonorAvailabilityStatus.RESERVED) {
            throw new IllegalStateException("Cannot change availability while reserved for an active blood request.");
        }
        DonorAvailabilityStatus next = profile.isAvailable()
                ? DonorAvailabilityStatus.UNAVAILABLE
                : DonorAvailabilityStatus.AVAILABLE;
        profile.setAvailabilityStatus(next);
        donorProfileRepository.save(profile);
    }

    @Override
    public void changeAvailability(Long donorId, DonorAvailabilityStatus newStatus) {
        DonorProfile profile = findById(donorId);
        if (newStatus == null || newStatus == DonorAvailabilityStatus.RESERVED) {
            throw new IllegalArgumentException("Manual status change only supports AVAILABLE or UNAVAILABLE.");
        }
        if (profile.getAvailabilityStatus() == DonorAvailabilityStatus.RESERVED || profile.getAssignedRequest() != null) {
            throw new IllegalStateException("Cannot manually change availability while donor is RESERVED for an active assignment. Cancel or complete the assignment first.");
        }
        profile.setAvailabilityStatus(newStatus);
        donorProfileRepository.save(profile);
    }

    @Override
    public void assignToRequest(Long donorId, Long requestId) {
        DonorProfile profile = findById(donorId);
        if (profile.getAvailabilityStatus() != DonorAvailabilityStatus.AVAILABLE) {
            throw new IllegalStateException("Only AVAILABLE donors can be assigned. Current status: " + profile.getAvailabilityStatus());
        }
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));
        if (request.getStatus() == RequestStatus.FULFILLED || request.getStatus() == RequestStatus.CANCELLED) {
            throw new IllegalStateException("Cannot assign donor to a " + request.getStatus() + " request.");
        }

        profile.setAssignedRequest(request);
        profile.setAvailabilityStatus(DonorAvailabilityStatus.RESERVED);
        donorProfileRepository.save(profile);

        if (request.getStatus() == RequestStatus.PENDING) {
            request.setStatus(RequestStatus.ACCEPTED);
            bloodRequestRepository.save(request);
        }
    }

    @Override
    public void cancelAssignment(Long donorId) {
        DonorProfile profile = findById(donorId);
        if (profile.getAvailabilityStatus() != DonorAvailabilityStatus.RESERVED && profile.getAssignedRequest() == null) {
            throw new IllegalStateException("Donor does not have an active reservation.");
        }
        BloodRequest assigned = profile.getAssignedRequest();
        profile.setAssignedRequest(null);
        profile.setAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE);
        donorProfileRepository.save(profile);

        if (assigned != null && assigned.getStatus() == RequestStatus.ACCEPTED) {
            assigned.setStatus(RequestStatus.PENDING);
            bloodRequestRepository.save(assigned);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countAvailable() {
        return donorProfileRepository.countByAvailabilityStatus(DonorAvailabilityStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByAvailabilityStatus(DonorAvailabilityStatus status) {
        return donorProfileRepository.countByAvailabilityStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotal() {
        return donorProfileRepository.count();
    }
}
