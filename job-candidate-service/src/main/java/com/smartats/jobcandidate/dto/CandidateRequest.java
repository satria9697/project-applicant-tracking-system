package com.smartats.jobcandidate.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CandidateRequest(
        @NotBlank(message = "Candidate name is required")
        String name,

        @NotNull(message = "Expected salary is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Expected salary must be greater than 0")
        BigDecimal expectedSalary,

        @NotNull(message = "Years of experience is required")
        @Min(value = 0, message = "Years of experience cannot be negative")
        Integer yearsOfExperience,

        @NotEmpty(message = "At least one skill must be provided")
        List<@NotBlank(message = "Skill name cannot be blank") String> skills
) {
}
