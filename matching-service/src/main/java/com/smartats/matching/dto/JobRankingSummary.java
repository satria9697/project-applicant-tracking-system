package com.smartats.matching.dto;

import java.util.List;
import java.util.Map;

public record JobRankingSummary(
        Long jobId,
        String jobTitle,
        String strategyUsed,
        long totalEvaluated,
        long passedCount,
        double averageScore,
        double highestScore,
        List<RankedCandidate> qualifiedCandidates,
        Map<String, Long> missingSkillFrequency
) {
    public record RankedCandidate(int position, Long candidateId, String candidateName, double finalScore) {
    }
}
