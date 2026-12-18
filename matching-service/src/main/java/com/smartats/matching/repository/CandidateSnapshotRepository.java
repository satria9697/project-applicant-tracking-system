package com.smartats.matching.repository;

import com.smartats.matching.entity.CandidateSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateSnapshotRepository extends JpaRepository<CandidateSnapshot, Long> {
}
