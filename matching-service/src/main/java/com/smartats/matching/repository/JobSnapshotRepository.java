package com.smartats.matching.repository;

import com.smartats.matching.entity.JobSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobSnapshotRepository extends JpaRepository<JobSnapshot, Long> {
}
