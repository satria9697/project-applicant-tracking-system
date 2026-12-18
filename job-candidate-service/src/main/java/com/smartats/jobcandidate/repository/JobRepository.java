package com.smartats.jobcandidate.repository;

import com.smartats.jobcandidate.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
}
