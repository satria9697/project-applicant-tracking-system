package com.smartats.matching.dto;

public record BestFitResponse(
        Long candidateId,
        String candidateName,
        Long bestJobId,
        String bestJobTitle,
        double finalScore,
        boolean passed
) {
}
