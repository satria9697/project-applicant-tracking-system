package com.smartats.matching.repository;

import com.smartats.matching.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    List<MatchResult> findByJobIdOrderByFinalScoreDesc(Long jobId);

    @Modifying
    @Query("DELETE FROM MatchResult m WHERE m.jobId = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);

    @Query(nativeQuery = true, value = """
            SELECT j.id                                                    AS jobId,
                   j.title                                                 AS jobTitle,
                   c.id                                                    AS candidateId,
                   c.name                                                  AS candidateName,
                   COUNT(jrs.skill_name)                                   AS requiredSkillCount,
                   COUNT(cs.skill_name)                                    AS matchedSkillCount,
                   ROUND(100.0 * COUNT(cs.skill_name) / COUNT(jrs.skill_name), 2) AS skillMatchPct,
                   c.expected_salary                                       AS expectedSalary,
                   j.max_salary_budget                                     AS maxSalaryBudget,
                   (c.expected_salary - j.max_salary_budget)               AS salaryGap
            FROM job_snapshots j
            JOIN job_snapshot_skills jrs
                 ON jrs.job_id = j.id
            CROSS JOIN candidate_snapshots c
            LEFT JOIN candidate_snapshot_skills cs
                 ON cs.candidate_id = c.id
                AND LOWER(cs.skill_name) = LOWER(jrs.skill_name)
            WHERE j.id = :jobId
            GROUP BY j.id, j.title, j.max_salary_budget, c.id, c.name, c.expected_salary
            HAVING 100.0 * COUNT(cs.skill_name) / COUNT(jrs.skill_name) >= :minMatchPct
            ORDER BY skillMatchPct DESC, salaryGap ASC
            """)
    List<SkillGapView> findSkillGapByJob(@Param("jobId") Long jobId,
                                         @Param("minMatchPct") BigDecimal minMatchPct);

    @Query(nativeQuery = true, value = """
            WITH scored AS (
                SELECT m.job_id, m.job_title, m.candidate_id, m.candidate_name,
                       m.final_score, m.strategy_used, m.passed
                FROM match_results m
            ),
            ranked AS (
                SELECT s.*,
                       DENSE_RANK() OVER (PARTITION BY s.job_id ORDER BY s.final_score DESC) AS candidate_rank
                FROM scored s
            )
            SELECT r.job_id         AS jobId,
                   r.job_title      AS jobTitle,
                   r.candidate_rank AS candidateRank,
                   r.candidate_id   AS candidateId,
                   r.candidate_name AS candidateName,
                   r.final_score    AS finalScore,
                   r.strategy_used  AS strategyUsed,
                   r.passed         AS passed
            FROM ranked r
            WHERE r.candidate_rank <= :topN
            ORDER BY r.job_id, r.candidate_rank, r.candidate_name
            """)
    List<CandidateRankView> findTopRankedPerJob(@Param("topN") int topN);

    @Query(nativeQuery = true, value = """
            WITH job_scores AS (
                SELECT m.job_id, m.job_title, m.candidate_id, m.candidate_name,
                       m.final_score, m.strategy_used, m.passed
                FROM match_results m
                WHERE m.job_id = :jobId
            )
            SELECT js.job_id         AS jobId,
                   js.job_title      AS jobTitle,
                   DENSE_RANK() OVER (PARTITION BY js.job_id ORDER BY js.final_score DESC) AS candidateRank,
                   js.candidate_id   AS candidateId,
                   js.candidate_name AS candidateName,
                   js.final_score    AS finalScore,
                   js.strategy_used  AS strategyUsed,
                   js.passed         AS passed
            FROM job_scores js
            ORDER BY candidateRank, js.candidate_name
            """)
    List<CandidateRankView> findRankingByJob(@Param("jobId") Long jobId);
}
