package com.bloodconnect.service;

import com.bloodconnect.entity.*;
import com.bloodconnect.exception.ResourceNotFoundException;
import com.bloodconnect.repository.BloodRequestRepository;
import com.bloodconnect.repository.DonationRecordRepository;
import com.bloodconnect.repository.DonorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class DonationRecordServiceImpl implements DonationRecordService {

    private final DonationRecordRepository donationRecordRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final BloodRequestRepository bloodRequestRepository;

    public DonationRecordServiceImpl(DonationRecordRepository donationRecordRepository,
                                     DonorProfileRepository donorProfileRepository,
                                     BloodRequestRepository bloodRequestRepository) {
        this.donationRecordRepository = donationRecordRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.bloodRequestRepository = bloodRequestRepository;
    }

    @Override
    public DonationRecord createRecord(Long donorProfileId, Long requestId, int units, String notes) {
        return recordDonation(donorProfileId, requestId, LocalDate.now(), units, null, notes);
    }

    @Override
    public DonationRecord recordDonation(Long donorProfileId, Long requestId, LocalDate donationDate,
                                         int units, String recipientName, String notes) {
        if (units < 1) {
            throw new IllegalArgumentException("Units donated must be at least 1.");
        }
        LocalDate effectiveDate = (donationDate != null) ? donationDate : LocalDate.now();
        if (effectiveDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Donation date cannot be in the future.");
        }

        DonorProfile donor = donorProfileRepository.findById(donorProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found with ID: " + donorProfileId));

        BloodRequest request = null;
        if (requestId != null) {
            request = bloodRequestRepository.findById(requestId)
                    .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));
            if (donationRecordRepository.existsByDonorIdAndBloodRequestIdAndStatus(
                    donorProfileId, requestId, DonationStatus.COMPLETED)) {
                throw new IllegalStateException("A completed donation for this donor and blood request is already recorded.");
            }
        }

        if (donationRecordRepository.existsByDonorIdAndDonationDateAndStatus(
                donorProfileId, effectiveDate, DonationStatus.COMPLETED)) {
            throw new IllegalStateException("A completed donation for this donor on " + effectiveDate + " already exists.");
        }

        DonationRecord record = new DonationRecord();
        record.setDonor(donor);
        record.setBloodRequest(request);
        record.setDonationDate(effectiveDate);
        record.setUnitsDonated(units);
        record.setStatus(DonationStatus.COMPLETED);
        if (recipientName != null && !recipientName.isBlank()) {
            record.setRecipientName(recipientName.trim());
        } else if (request != null) {
            record.setRecipientName(request.getPatientName());
        }
        record.setNotes(notes);

        DonationRecord saved = donationRecordRepository.save(record);

        if (request != null) {
            request.setStatus(RequestStatus.FULFILLED);
            bloodRequestRepository.save(request);
        }

        // Clear active assignment if completing the assigned request (or if donor was reserved for this request)
        if (donor.getAssignedRequest() != null &&
                (request == null || donor.getAssignedRequest().getId().equals(request.getId()))) {
            donor.setAssignedRequest(null);
            donor.setAvailabilityStatus(DonorAvailabilityStatus.UNAVAILABLE);
        } else if (donor.getAvailabilityStatus() == DonorAvailabilityStatus.AVAILABLE) {
            donor.setAvailabilityStatus(DonorAvailabilityStatus.UNAVAILABLE);
        }

        syncDonorStatsFromHistory(donor);
        return saved;
    }

    @Override
    public void cancelDonation(Long recordId) {
        DonationRecord record = donationRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation record not found with ID: " + recordId));
        if (record.getStatus() == DonationStatus.CANCELLED) {
            throw new IllegalStateException("Donation record is already cancelled.");
        }
        record.setStatus(DonationStatus.CANCELLED);
        donationRecordRepository.save(record);

        if (record.getDonor() != null) {
            syncDonorStatsFromHistory(record.getDonor());
        }
    }

    private void syncDonorStatsFromHistory(DonorProfile donor) {
        List<DonationRecord> records = donationRecordRepository.findByDonorIdOrderByDonationDateDescIdDesc(donor.getId());
        long completedCount = records.stream()
                .filter(r -> r.getStatus() == DonationStatus.COMPLETED)
                .count();
        LocalDate latestDate = records.stream()
                .filter(r -> r.getStatus() == DonationStatus.COMPLETED && r.getDonationDate() != null)
                .map(DonationRecord::getDonationDate)
                .findFirst()
                .orElse(null);

        donor.setTotalDonations((int) completedCount);
        donor.setLastDonationDate(latestDate);
        donorProfileRepository.save(donor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationRecord> findByDonorId(Long donorId) {
        return donationRecordRepository.findByDonorIdOrderByDonationDateDescIdDesc(donorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationRecord> findByRequestId(Long requestId) {
        return donationRecordRepository.findByBloodRequestId(requestId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countCompletedByDonorId(Long donorId) {
        return donationRecordRepository.countByDonorIdAndStatus(donorId, DonationStatus.COMPLETED);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalCompleted() {
        return donationRecordRepository.countByStatus(DonationStatus.COMPLETED);
    }
}
