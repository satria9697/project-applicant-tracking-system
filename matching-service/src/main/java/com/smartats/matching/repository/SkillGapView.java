package com.smartats.matching.repository;

import java.math.BigDecimal;


public interface SkillGapView {
    Long getJobId();
    String getJobTitle();
    Long getCandidateId();
    String getCandidateName();
    Long getRequiredSkillCount();
    Long getMatchedSkillCount();
    BigDecimal getSkillMatchPct();
    BigDecimal getExpectedSalary();
    BigDecimal getMaxSalaryBudget();
    BigDecimal getSalaryGap();
}
