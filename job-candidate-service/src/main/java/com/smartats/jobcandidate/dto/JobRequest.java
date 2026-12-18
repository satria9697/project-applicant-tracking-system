package com.smartats.jobcandidate.dto;

import com.smartats.jobcandidate.entity.JobType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record JobRequest(
        @NotBlank(message = "Job title is required")
        String title,

        @NotNull(message = "Job type is required (SPECIALIST or JUNIOR)")
        JobType jobType,

        @NotNull(message = "Max salary budget is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Max salary budget must be greater than 0")
        BigDecimal maxSalaryBudget,

        @Min(value = 0, message = "Minimum years of experience cannot be negative")
        Integer minYearsExperience,

        @NotEmpty(message = "At least one required skill must be provided")
        List<@NotBlank(message = "Skill name cannot be blank") String> requiredSkills
) {
}
