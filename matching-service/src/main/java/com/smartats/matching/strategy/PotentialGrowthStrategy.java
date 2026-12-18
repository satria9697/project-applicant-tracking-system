package com.smartats.matching.strategy;

import com.smartats.matching.client.CandidateDto;
import com.smartats.matching.client.JobDto;
import org.springframework.stereotype.Component;

import static com.smartats.matching.strategy.ScoringSupport.*;

@Component(PotentialGrowthStrategy.JOB_TYPE)
public class PotentialGrowthStrategy implements ScoringStrategy {

    public static final String JOB_TYPE = "JUNIOR";

    private static final double SKILL_WEIGHT = 0.45;
    private static final double SALARY_WEIGHT = 0.40;
    private static final double EXPERIENCE_WEIGHT = 0.15;
    private static final double BONUS_PER_EXTRA_SKILL = 5.0;

    @Override
    public ScoreBreakdown score(JobDto job, CandidateDto candidate) {
        SkillMatch match = matchSkills(job, candidate);

        double skill = clamp(match.coverage() * 100 + match.extraSkillCount() * BONUS_PER_EXTRA_SKILL);

        double salary = salaryFit(candidate.expectedSalary(), job.maxSalaryBudget(), 3.0);

        // Junior: 0 tahun tetap dapat nilai dasar 50, penuh pada 2 tahun
        double experience = clamp(50 + candidate.years() * 25.0);

        double total = skill * SKILL_WEIGHT + salary * SALARY_WEIGHT + experience * EXPERIENCE_WEIGHT;

        return new ScoreBreakdown(round2(skill), round2(experience), round2(salary), round2(total),
                match.matched(), match.missing());
    }

    @Override
    public String displayName() {
        return "PotentialGrowthStrategy";
    }
}
