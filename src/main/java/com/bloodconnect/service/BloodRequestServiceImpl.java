package com.bloodconnect.service;

import com.bloodconnect.dto.BloodRequestDto;
import com.bloodconnect.entity.*;
import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.repository.BloodRequestRepository;
import com.bloodconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BloodRequestServiceImpl implements BloodRequestService {

    private final BloodRequestRepository bloodRequestRepository;
    private final UserRepository userRepository;

    public BloodRequestServiceImpl(BloodRequestRepository bloodRequestRepository, UserRepository userRepository) {
        this.bloodRequestRepository = bloodRequestRepository;
        this.userRepository = userRepository;
    }

    @Override
    public BloodRequest createRequest(Long requesterId, BloodRequestDto dto) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BloodRequest request = new BloodRequest();
        request.setRequester(requester);
        request.setPatientName(dto.getPatientName());
        request.setBloodGroup(BloodGroup.fromDisplayName(dto.getBloodGroup()));
        request.setUnitsRequired(dto.getUnitsRequired());
        request.setHospitalName(dto.getHospitalName());
        request.setCity(dto.getCity());
        request.setContactPhone(dto.getContactPhone());
        request.setAdditionalNotes(dto.getAdditionalNotes());
        request.setStatus(RequestStatus.PENDING);

        if (dto.getRequiredDate() != null) {
            request.setRequiredDate(dto.getRequiredDate());
        }
        if (dto.getUrgencyLevel() != null && !dto.getUrgencyLevel().isBlank()) {
            request.setUrgencyLevel(UrgencyLevel.valueOf(dto.getUrgencyLevel().toUpperCase()));
        } else {
            request.setUrgencyLevel(UrgencyLevel.NORMAL);
        }

        return bloodRequestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public BloodRequest findById(Long id) {
        return bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequest> findByRequesterId(Long requesterId) {
        return bloodRequestRepository.findByRequesterId(requesterId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequest> findAll() {
        return bloodRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequest> findByStatus(RequestStatus status) {
        return bloodRequestRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequest> findRecent() {
        return bloodRequestRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    public void updateStatus(Long requestId, RequestStatus status) {
        BloodRequest request = findById(requestId);
        request.setStatus(status);
        bloodRequestRepository.save(request);
    }

    @Override
    public void cancelRequest(Long requestId, Long userId) {
        BloodRequest request = findById(requestId);
        if (!request.getRequester().getId().equals(userId)) {
            throw new RuntimeException("You can only cancel your own requests.");
        }
        request.setStatus(RequestStatus.CANCELLED);
        bloodRequestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(RequestStatus status) {
        return bloodRequestRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return bloodRequestRepository.count();
    }
}
