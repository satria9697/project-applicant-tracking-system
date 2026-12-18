package com.smartats.matching.dto;

import com.smartats.matching.entity.MatchResult;

import java.time.LocalDateTime;
import java.util.List;

public record MatchResultResponse(
        Long id,
        Long jobId,
        String jobTitle,
        Long candidateId,
        String candidateName,
        String strategyUsed,
        double skillScore,
        double experienceScore,
        double salaryScore,
        double finalScore,
        boolean passed,
        List<String> matchedSkills,
        List<String> missingSkills,
        LocalDateTime evaluatedAt
) {
    public static MatchResultResponse fromEntity(MatchResult m) {
        return new MatchResultResponse(
                m.getId(), m.getJobId(), m.getJobTitle(), m.getCandidateId(), m.getCandidateName(),
                m.getStrategyUsed(), m.getSkillScore(), m.getExperienceScore(), m.getSalaryScore(),
                m.getFinalScore(), m.getPassed(), m.getMatchedSkillList(), m.getMissingSkillList(),
                m.getEvaluatedAt());
    }
}
