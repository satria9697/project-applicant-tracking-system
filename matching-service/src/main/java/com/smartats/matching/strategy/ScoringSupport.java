package com.smartats.matching.strategy;

import com.smartats.matching.client.CandidateDto;
import com.smartats.matching.client.JobDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


public final class ScoringSupport {

    private ScoringSupport() {
    }

    public record SkillMatch(List<String> matched, List<String> missing, int extraSkillCount) {

        public double coverage() {
            int total = matched.size() + missing.size();
            return total == 0 ? 1.0 : (double) matched.size() / total;
        }
    }

    public static SkillMatch matchSkills(JobDto job, CandidateDto candidate) {
        // Normalisasi skill kandidat ke lower-case agar pencocokan case-insensitive
        Set<String> owned = candidate.skills().stream()
                .map(ScoringSupport::normalize)
                .collect(Collectors.toSet());

        // Partisi skill wajib menjadi terpenuhi (true) / belum (false)
        Map<Boolean, List<String>> partition = job.requiredSkills().stream()
                .collect(Collectors.partitioningBy(skill -> owned.contains(normalize(skill))));

        Set<String> required = job.requiredSkills().stream()
                .map(ScoringSupport::normalize)
                .collect(Collectors.toSet());
        int extras = (int) owned.stream().filter(skill -> !required.contains(skill)).count();

        return new SkillMatch(partition.get(true), partition.get(false), extras);
    }

    public static double salaryFit(BigDecimal expected, BigDecimal budget, double penaltyPerPercent) {
        if (expected == null || budget == null || budget.signum() <= 0) {
            return 0;
        }
        if (expected.compareTo(budget) <= 0) {
            return 100;
        }
        double overPct = expected.subtract(budget)
                .multiply(BigDecimal.valueOf(100))
                .divide(budget, 4, RoundingMode.HALF_UP)
                .doubleValue();
        return clamp(100 - overPct * penaltyPerPercent);
    }

    public static double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    public static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static String normalize(String skill) {
        return skill.trim().toLowerCase(Locale.ROOT);
    }
}
