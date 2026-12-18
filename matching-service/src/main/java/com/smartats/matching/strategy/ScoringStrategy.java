package com.smartats.matching.strategy;

import com.smartats.matching.client.CandidateDto;
import com.smartats.matching.client.JobDto;

public interface ScoringStrategy {

    ScoreBreakdown score(JobDto job, CandidateDto candidate);

    String displayName();
}
