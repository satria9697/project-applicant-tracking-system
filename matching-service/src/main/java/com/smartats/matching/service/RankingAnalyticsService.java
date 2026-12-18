package com.smartats.matching.service;

import com.smartats.matching.repository.CandidateRankView;
import com.smartats.matching.repository.MatchResultRepository;
import com.smartats.matching.repository.SkillGapView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RankingAnalyticsService {

    private final MatchResultRepository matchResultRepository;

    public RankingAnalyticsService(MatchResultRepository matchResultRepository) {
        this.matchResultRepository = matchResultRepository;
    }

    @Transactional(readOnly = true)
    public List<SkillGapView> skillGap(Long jobId, BigDecimal minMatchPct) {
        return matchResultRepository.findSkillGapByJob(jobId, minMatchPct);
    }

    @Transactional(readOnly = true)
    public List<CandidateRankView> topRankedPerJob(int topN) {
        return matchResultRepository.findTopRankedPerJob(topN);
    }

    @Transactional(readOnly = true)
    public List<CandidateRankView> rankingForJob(Long jobId) {
        return matchResultRepository.findRankingByJob(jobId);
    }
}
