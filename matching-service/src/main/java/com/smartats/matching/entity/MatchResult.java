package com.smartats.matching.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "match_results",
        uniqueConstraints = @UniqueConstraint(name = "uk_match_job_candidate", columnNames = {"job_id", "candidate_id"}))
public class MatchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "candidate_name", nullable = false)
    private String candidateName;

    @Column(name = "strategy_used", nullable = false, length = 60)
    private String strategyUsed;

    @Column(name = "skill_score", nullable = false)
    private Double skillScore;

    @Column(name = "experience_score", nullable = false)
    private Double experienceScore;

    @Column(name = "salary_score", nullable = false)
    private Double salaryScore;

    @Column(name = "final_score", nullable = false)
    private Double finalScore;

    @Column(nullable = false)
    private Boolean passed;

    @Column(name = "matched_skills", length = 1000)
    private String matchedSkills;

    @Column(name = "missing_skills", length = 1000)
    private String missingSkills;

    @Column(name = "evaluated_at", nullable = false)
    private LocalDateTime evaluatedAt;

    protected MatchResult() {
    }

    public MatchResult(Long jobId, String jobTitle, Long candidateId, String candidateName, String strategyUsed,
                       double skillScore, double experienceScore, double salaryScore, double finalScore,
                       boolean passed, List<String> matchedSkills, List<String> missingSkills) {
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.strategyUsed = strategyUsed;
        this.skillScore = skillScore;
        this.experienceScore = experienceScore;
        this.salaryScore = salaryScore;
        this.finalScore = finalScore;
        this.passed = passed;
        this.matchedSkills = String.join(",", matchedSkills);
        this.missingSkills = String.join(",", missingSkills);
        this.evaluatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getJobId() { return jobId; }
    public String getJobTitle() { return jobTitle; }
    public Long getCandidateId() { return candidateId; }
    public String getCandidateName() { return candidateName; }
    public String getStrategyUsed() { return strategyUsed; }
    public Double getSkillScore() { return skillScore; }
    public Double getExperienceScore() { return experienceScore; }
    public Double getSalaryScore() { return salaryScore; }
    public Double getFinalScore() { return finalScore; }
    public Boolean getPassed() { return passed; }
    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }

    public List<String> getMatchedSkillList() {
        return splitCsv(matchedSkills);
    }

    public List<String> getMissingSkillList() {
        return splitCsv(missingSkills);
    }

    private static List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
