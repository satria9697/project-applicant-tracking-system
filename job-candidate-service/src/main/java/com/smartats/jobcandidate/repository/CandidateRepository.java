package com.smartats.jobcandidate.repository;

import com.smartats.jobcandidate.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}
