package com.smartats.matching.dto;

import java.util.List;

public record EvaluationReport(
        int jobsEvaluated,
        int candidatesEvaluated,
        int totalPairs,
        long passedPairs,
        double passingGrade,
        List<JobRankingSummary> summaries
) {
}
