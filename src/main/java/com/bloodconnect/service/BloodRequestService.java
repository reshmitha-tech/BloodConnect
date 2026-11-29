package com.bloodconnect.service;

import com.bloodconnect.dto.BloodRequestDto;
import com.bloodconnect.entity.BloodRequest;
import com.bloodconnect.entity.RequestStatus;

import java.util.List;

public interface BloodRequestService {
    BloodRequest createRequest(Long requesterId, BloodRequestDto dto);
    BloodRequest findById(Long id);
    List<BloodRequest> findByRequesterId(Long requesterId);
    List<BloodRequest> findAll();
    List<BloodRequest> findByStatus(RequestStatus status);
    List<BloodRequest> findRecent();
    void updateStatus(Long requestId, RequestStatus status);
    void cancelRequest(Long requestId, Long userId);
    long countByStatus(RequestStatus status);
    long countAll();
}
