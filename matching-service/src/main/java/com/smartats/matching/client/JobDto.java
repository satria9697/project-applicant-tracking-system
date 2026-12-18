package com.smartats.matching.client;

import java.math.BigDecimal;
import java.util.List;


public record JobDto(
        Long id,
        String title,
        String jobType,
        BigDecimal maxSalaryBudget,
        Integer minYearsExperience,
        List<String> requiredSkills
) {
    public List<String> requiredSkills() {
        return requiredSkills == null ? List.of() : requiredSkills;
    }

    public int minYears() {
        return minYearsExperience == null ? 0 : minYearsExperience;
    }
}
