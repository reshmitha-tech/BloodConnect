package com.bloodconnect.repository;

import com.bloodconnect.entity.BloodGroup;
import com.bloodconnect.entity.DonorAvailabilityStatus;
import com.bloodconnect.entity.DonorProfile;
import com.bloodconnect.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DonorProfileRepository extends JpaRepository<DonorProfile, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    List<DonorProfile> findAll();

    @Override
    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    Optional<DonorProfile> findById(Long id);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    Optional<DonorProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    Optional<DonorProfile> findByUser(User user);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    List<DonorProfile> findByBloodGroupAndAvailableTrue(BloodGroup bloodGroup);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    List<DonorProfile> findByBloodGroupAndCityContainingIgnoreCaseAndAvailableTrue(BloodGroup bloodGroup, String city);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    List<DonorProfile> findByCityContainingIgnoreCase(String city);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    List<DonorProfile> findByAvailableTrue();

    long countByAvailableTrue();

    long countByAvailabilityStatus(DonorAvailabilityStatus status);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    @Query("SELECT DISTINCT d FROM DonorProfile d WHERE " +
           "(:bloodGroup IS NULL OR d.bloodGroup = :bloodGroup) AND " +
           "(:status IS NULL OR d.availabilityStatus = :status OR (:status = com.bloodconnect.entity.DonorAvailabilityStatus.AVAILABLE AND d.availabilityStatus IS NULL AND d.available = true)) AND " +
           "(:city IS NULL OR :city = '' OR (d.city IS NOT NULL AND LOWER(d.city) LIKE LOWER(CONCAT('%', :city, '%')))) " +
           "ORDER BY d.id DESC")
    List<DonorProfile> findWithFilters(@Param("bloodGroup") BloodGroup bloodGroup,
                                       @Param("status") DonorAvailabilityStatus status,
                                       @Param("city") String city);

    @EntityGraph(attributePaths = {"user", "assignedRequest"})
    @Query("SELECT DISTINCT d FROM DonorProfile d WHERE " +
           "(:bloodGroup IS NULL OR d.bloodGroup = :bloodGroup) AND " +
           "(d.availabilityStatus = com.bloodconnect.entity.DonorAvailabilityStatus.AVAILABLE OR (d.availabilityStatus IS NULL AND d.available = true)) AND " +
           "(:city IS NULL OR :city = '' OR (d.city IS NOT NULL AND LOWER(d.city) LIKE LOWER(CONCAT('%', :city, '%')))) " +
           "ORDER BY d.id DESC")
    List<DonorProfile> findEligibleDonors(@Param("bloodGroup") BloodGroup bloodGroup,
                                          @Param("city") String city);
}
