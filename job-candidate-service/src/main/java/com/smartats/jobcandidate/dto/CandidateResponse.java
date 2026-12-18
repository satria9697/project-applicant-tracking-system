package com.smartats.jobcandidate.dto;

import com.smartats.jobcandidate.entity.Candidate;

import java.math.BigDecimal;
import java.util.List;

public record CandidateResponse(
        Long id,
        String name,
        BigDecimal expectedSalary,
        Integer yearsOfExperience,
        List<String> skills
) {
    public static CandidateResponse fromEntity(Candidate candidate) {
        return new CandidateResponse(
                candidate.getId(),
                candidate.getName(),
                candidate.getExpectedSalary(),
                candidate.getYearsOfExperience(),
                List.copyOf(candidate.getSkills())
        );
    }
}
