package com.joiningguard.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.joiningguard.entity.CheckIn;
import com.joiningguard.entity.Placement;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    List<CheckIn> findByPlacementIdOrderByScheduledDate(Long placementId);
    List<CheckIn> findByStatusAndScheduledDateLessThanEqual(CheckIn.Status status, LocalDate date);
    List<CheckIn> findByPlacementIdAndStatusIn(Long placementId, List<CheckIn.Status> statuses);
    List<CheckIn> findByRiskLevelInAndPlacementStatus(List<String> levels, Placement.Status status);
}
