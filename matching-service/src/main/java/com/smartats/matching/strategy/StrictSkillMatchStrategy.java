package com.smartats.matching.strategy;

import com.smartats.matching.client.CandidateDto;
import com.smartats.matching.client.JobDto;
import org.springframework.stereotype.Component;

import static com.smartats.matching.strategy.ScoringSupport.*;

@Component(StrictSkillMatchStrategy.JOB_TYPE)
public class StrictSkillMatchStrategy implements ScoringStrategy {

    public static final String JOB_TYPE = "SPECIALIST";

    private static final double SKILL_WEIGHT = 0.60;
    private static final double EXPERIENCE_WEIGHT = 0.30;
    private static final double SALARY_WEIGHT = 0.10;

    @Override
    public ScoreBreakdown score(JobDto job, CandidateDto candidate) {
        SkillMatch match = matchSkills(job, candidate);

        // Strict: kecocokan skill dipangkatkan agar kekurangan skill wajib terasa signifikan
        double skill = clamp(Math.pow(match.coverage(), 1.5) * 100);

        int minYears = Math.max(job.minYears(), 1);
        double experience = clamp((double) candidate.years() / minYears * 100);

        double salary = salaryFit(candidate.expectedSalary(), job.maxSalaryBudget(), 2.0);

        double total = skill * SKILL_WEIGHT + experience * EXPERIENCE_WEIGHT + salary * SALARY_WEIGHT;

        return new ScoreBreakdown(round2(skill), round2(experience), round2(salary), round2(total),
                match.matched(), match.missing());
    }

    @Override
    public String displayName() {
        return "StrictSkillMatchStrategy";
    }
}
