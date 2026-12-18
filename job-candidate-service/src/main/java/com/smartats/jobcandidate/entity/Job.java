package com.smartats.jobcandidate.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", nullable = false, length = 30)
    private JobType jobType;

    @Column(name = "max_salary_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal maxSalaryBudget;

    @Column(name = "min_years_experience", nullable = false)
    private Integer minYearsExperience;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_required_skills", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill_name", nullable = false)
    private List<String> requiredSkills = new ArrayList<>();

    public Job() {
    }

    public Job(String title, JobType jobType, BigDecimal maxSalaryBudget, Integer minYearsExperience, List<String> requiredSkills) {
        this.title = title;
        this.jobType = jobType;
        this.maxSalaryBudget = maxSalaryBudget;
        this.minYearsExperience = minYearsExperience;
        this.requiredSkills = new ArrayList<>(requiredSkills);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public JobType getJobType() {
        return jobType;
    }

    public void setJobType(JobType jobType) {
        this.jobType = jobType;
    }

    public BigDecimal getMaxSalaryBudget() {
        return maxSalaryBudget;
    }

    public void setMaxSalaryBudget(BigDecimal maxSalaryBudget) {
        this.maxSalaryBudget = maxSalaryBudget;
    }

    public Integer getMinYearsExperience() {
        return minYearsExperience;
    }

    public void setMinYearsExperience(Integer minYearsExperience) {
        this.minYearsExperience = minYearsExperience;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = new ArrayList<>(requiredSkills);
    }
}
