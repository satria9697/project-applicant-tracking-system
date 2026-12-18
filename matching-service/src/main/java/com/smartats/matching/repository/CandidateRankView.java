package com.smartats.matching.repository;

public interface CandidateRankView {
    Long getJobId();
    String getJobTitle();
    Long getCandidateRank();
    Long getCandidateId();
    String getCandidateName();
    Double getFinalScore();
    String getStrategyUsed();
    Boolean getPassed();
}
