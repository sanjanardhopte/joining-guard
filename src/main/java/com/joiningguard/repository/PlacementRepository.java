package com.joiningguard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.joiningguard.entity.Placement;

public interface PlacementRepository extends JpaRepository<Placement, Long> {}