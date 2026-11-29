package com.bloodconnect.service;

import com.bloodconnect.entity.DonationRecord;

import java.time.LocalDate;
import java.util.List;

public interface DonationRecordService {
    DonationRecord createRecord(Long donorProfileId, Long requestId, int units, String notes);
    DonationRecord recordDonation(Long donorProfileId, Long requestId, LocalDate donationDate, int units, String recipientName, String notes);
    void cancelDonation(Long recordId);
    List<DonationRecord> findByDonorId(Long donorId);
    List<DonationRecord> findByRequestId(Long requestId);
    long countCompletedByDonorId(Long donorId);
    long countTotalCompleted();
}
