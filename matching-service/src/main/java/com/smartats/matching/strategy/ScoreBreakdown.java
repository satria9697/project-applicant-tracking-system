package com.smartats.matching.strategy;

import java.util.List;

public record ScoreBreakdown(
        double skillScore,
        double experienceScore,
        double salaryScore,
        double finalScore,
        List<String> matchedSkills,
        List<String> missingSkills
) {
}
