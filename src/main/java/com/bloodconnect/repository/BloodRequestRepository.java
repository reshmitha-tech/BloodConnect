package com.bloodconnect.repository;

import com.bloodconnect.entity.BloodGroup;
import com.bloodconnect.entity.BloodRequest;
import com.bloodconnect.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {

    List<BloodRequest> findByRequesterId(Long requesterId);

    List<BloodRequest> findByStatus(RequestStatus status);

    List<BloodRequest> findByBloodGroup(BloodGroup bloodGroup);

    long countByStatus(RequestStatus status);

    List<BloodRequest> findAllByOrderByCreatedAtDesc();

    List<BloodRequest> findTop10ByOrderByCreatedAtDesc();
}
