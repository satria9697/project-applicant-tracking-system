package com.smartats.matching.client;

import java.math.BigDecimal;
import java.util.List;


public record CandidateDto(
        Long id,
        String name,
        BigDecimal expectedSalary,
        Integer yearsOfExperience,
        List<String> skills
) {
    public List<String> skills() {
        return skills == null ? List.of() : skills;
    }

    public int years() {
        return yearsOfExperience == null ? 0 : yearsOfExperience;
    }
}
