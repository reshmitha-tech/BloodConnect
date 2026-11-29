package com.bloodconnect.repository;

import com.bloodconnect.entity.DonationRecord;
import com.bloodconnect.entity.DonationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonationRecordRepository extends JpaRepository<DonationRecord, Long> {

    @EntityGraph(attributePaths = {"donor", "bloodRequest"})
    List<DonationRecord> findByDonorId(Long donorId);

    @EntityGraph(attributePaths = {"donor", "bloodRequest"})
    List<DonationRecord> findByDonorIdOrderByDonationDateDescIdDesc(Long donorId);

    @EntityGraph(attributePaths = {"donor", "bloodRequest"})
    List<DonationRecord> findByBloodRequestId(Long requestId);

    long countByDonorIdAndStatus(Long donorId, DonationStatus status);

    long countByStatus(DonationStatus status);

    boolean existsByDonorIdAndBloodRequestIdAndStatus(Long donorId, Long bloodRequestId, DonationStatus status);

    boolean existsByDonorIdAndDonationDateAndStatus(Long donorId, LocalDate donationDate, DonationStatus status);
}
