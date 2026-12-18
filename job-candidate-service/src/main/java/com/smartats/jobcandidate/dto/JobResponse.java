package com.smartats.jobcandidate.dto;

import com.smartats.jobcandidate.entity.Job;
import com.smartats.jobcandidate.entity.JobType;

import java.math.BigDecimal;
import java.util.List;

public record JobResponse(
        Long id,
        String title,
        JobType jobType,
        BigDecimal maxSalaryBudget,
        Integer minYearsExperience,
        List<String> requiredSkills
) {
    public static JobResponse fromEntity(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getJobType(),
                job.getMaxSalaryBudget(),
                job.getMinYearsExperience(),
                List.copyOf(job.getRequiredSkills())
        );
    }
}
