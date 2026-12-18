package com.smartats.matching.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "candidate_snapshots")
public class CandidateSnapshot {

    @Id
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "expected_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal expectedSalary;

    @Column(name = "years_of_experience", nullable = false)
    private Integer yearsOfExperience;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "candidate_snapshot_skills", joinColumns = @JoinColumn(name = "candidate_id"))
    @Column(name = "skill_name", nullable = false)
    private List<String> skills = new ArrayList<>();

    protected CandidateSnapshot() {
    }

    public CandidateSnapshot(Long id, String name, BigDecimal expectedSalary,
                             Integer yearsOfExperience, List<String> skills) {
        this.id = id;
        this.name = name;
        this.expectedSalary = expectedSalary;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = new ArrayList<>(skills);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getExpectedSalary() { return expectedSalary; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public List<String> getSkills() { return skills; }
}
