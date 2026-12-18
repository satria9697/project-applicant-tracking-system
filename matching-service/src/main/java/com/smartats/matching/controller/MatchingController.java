package com.smartats.matching.controller;

import com.smartats.matching.dto.BestFitResponse;
import com.smartats.matching.dto.EvaluationReport;
import com.smartats.matching.dto.JobRankingSummary;
import com.smartats.matching.dto.MatchResultResponse;
import com.smartats.matching.repository.CandidateRankView;
import com.smartats.matching.repository.SkillGapView;
import com.smartats.matching.service.MatchingService;
import com.smartats.matching.service.RankingAnalyticsService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/matching")
@Validated
public class MatchingController {

    private final MatchingService matchingService;
    private final RankingAnalyticsService analyticsService;

    public MatchingController(MatchingService matchingService, RankingAnalyticsService analyticsService) {
        this.matchingService = matchingService;
        this.analyticsService = analyticsService;
    }

    // ---------- evaluasi (memanggil job-candidate-service via RestClient)

    @PostMapping("/evaluate")
    public EvaluationReport evaluateAll() {
        return matchingService.evaluateAll();
    }

    @PostMapping("/evaluate/jobs/{jobId}")
    public EvaluationReport evaluateJob(@PathVariable Long jobId) {
        return matchingService.evaluateJob(jobId);
    }

    // ---------- hasil tersimpan

    @GetMapping("/results")
    public List<MatchResultResponse> results(@RequestParam(required = false) Long jobId,
                                             @RequestParam(defaultValue = "false") boolean passedOnly) {
        return matchingService.findResults(jobId, passedOnly);
    }

    // ---------- analitik berbasis Java Stream

    @GetMapping("/analytics/summary")
    public List<JobRankingSummary> summary() {
        return matchingService.buildSummaries();
    }

    @GetMapping("/analytics/best-fit")
    public List<BestFitResponse> bestFit() {
        return matchingService.findBestFitPerCandidate();
    }

    // ---------- analitik berbasis native SQL

    @GetMapping("/analytics/rankings")
    public List<CandidateRankView> topRankings(@RequestParam(defaultValue = "3") @Min(1) @Max(100) int topN) {
        return analyticsService.topRankedPerJob(topN);
    }

    @GetMapping("/analytics/rankings/jobs/{jobId}")
    public List<CandidateRankView> rankingForJob(@PathVariable Long jobId) {
        return analyticsService.rankingForJob(jobId);
    }

    @GetMapping("/analytics/skill-gap/jobs/{jobId}")
    public List<SkillGapView> skillGap(@PathVariable Long jobId,
                                       @RequestParam(defaultValue = "0")
                                       @DecimalMin("0") @DecimalMax("100") BigDecimal minMatchPct) {
        return analyticsService.skillGap(jobId, minMatchPct);
    }
}
