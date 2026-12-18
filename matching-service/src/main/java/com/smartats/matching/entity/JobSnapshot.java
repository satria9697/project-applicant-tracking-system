package com.smartats.matching.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_snapshots")
public class JobSnapshot {

    @Id
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "job_type", nullable = false, length = 30)
    private String jobType;

    @Column(name = "max_salary_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal maxSalaryBudget;

    @Column(name = "min_years_experience", nullable = false)
    private Integer minYearsExperience;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_snapshot_skills", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill_name", nullable = false)
    private List<String> requiredSkills = new ArrayList<>();

    protected JobSnapshot() {
    }

    public JobSnapshot(Long id, String title, String jobType, BigDecimal maxSalaryBudget,
                       Integer minYearsExperience, List<String> requiredSkills) {
        this.id = id;
        this.title = title;
        this.jobType = jobType;
        this.maxSalaryBudget = maxSalaryBudget;
        this.minYearsExperience = minYearsExperience;
        this.requiredSkills = new ArrayList<>(requiredSkills);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getJobType() { return jobType; }
    public BigDecimal getMaxSalaryBudget() { return maxSalaryBudget; }
    public Integer getMinYearsExperience() { return minYearsExperience; }
    public List<String> getRequiredSkills() { return requiredSkills; }
}
