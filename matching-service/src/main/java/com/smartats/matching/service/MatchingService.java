package com.smartats.matching.service;

import com.smartats.matching.client.CandidateDto;
import com.smartats.matching.client.JobCandidateClient;
import com.smartats.matching.client.JobDto;
import com.smartats.matching.dto.BestFitResponse;
import com.smartats.matching.dto.EvaluationReport;
import com.smartats.matching.dto.JobRankingSummary;
import com.smartats.matching.dto.JobRankingSummary.RankedCandidate;
import com.smartats.matching.dto.MatchResultResponse;
import com.smartats.matching.entity.MatchResult;
import com.smartats.matching.exception.UnsupportedJobTypeException;
import com.smartats.matching.repository.MatchResultRepository;
import com.smartats.matching.strategy.ScoreBreakdown;
import com.smartats.matching.strategy.ScoringStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingService.class);

    private static final Comparator<MatchResult> BY_SCORE_DESC =
            Comparator.comparing(MatchResult::getFinalScore).reversed()
                    .thenComparing(MatchResult::getCandidateName);

    private final Map<String, ScoringStrategy> strategies;
    private final JobCandidateClient client;
    private final SnapshotSyncService snapshotSyncService;
    private final MatchResultRepository matchResultRepository;
    private final double passingGrade;

    public MatchingService(Map<String, ScoringStrategy> strategies,
                           JobCandidateClient client,
                           SnapshotSyncService snapshotSyncService,
                           MatchResultRepository matchResultRepository,
                           @Value("${matching.passing-grade:70}") double passingGrade) {
        this.strategies = Map.copyOf(strategies);
        this.client = client;
        this.snapshotSyncService = snapshotSyncService;
        this.matchResultRepository = matchResultRepository;
        this.passingGrade = passingGrade;
        log.info("Registered scoring strategies: {}", this.strategies.keySet());
    }

    // ------------------------------------------------------------------ evaluation

    @Transactional
    public EvaluationReport evaluateAll() {
        List<JobDto> jobs = client.fetchJobs();
        List<CandidateDto> candidates = client.fetchCandidates();
        snapshotSyncService.replaceAll(jobs, candidates);

        // flatMap: setiap lowongan x setiap kandidat -> satu MatchResult
        List<MatchResult> results = jobs.stream()
                .flatMap(job -> candidates.stream().map(candidate -> evaluate(job, candidate)))
                .toList();

        matchResultRepository.deleteAllInBatch();
        matchResultRepository.saveAll(results);
        return buildReport(jobs.size(), candidates.size(), results);
    }

    @Transactional
    public EvaluationReport evaluateJob(Long jobId) {
        JobDto job = client.fetchJob(jobId);
        List<CandidateDto> candidates = client.fetchCandidates();
        snapshotSyncService.replaceJobAndCandidates(job, candidates);

        List<MatchResult> results = candidates.stream()
                .map(candidate -> evaluate(job, candidate))
                .toList();

        matchResultRepository.deleteByJobId(jobId);
        matchResultRepository.flush();
        matchResultRepository.saveAll(results);
        return buildReport(1, candidates.size(), results);
    }

    private MatchResult evaluate(JobDto job, CandidateDto candidate) {
        ScoringStrategy strategy = resolveStrategy(job.jobType());
        ScoreBreakdown s = strategy.score(job, candidate);
        return new MatchResult(job.id(), job.title(), candidate.id(), candidate.name(), strategy.displayName(),
                s.skillScore(), s.experienceScore(), s.salaryScore(), s.finalScore(),
                s.finalScore() >= passingGrade, s.matchedSkills(), s.missingSkills());
    }

    private ScoringStrategy resolveStrategy(String jobType) {
        String key = jobType == null ? "" : jobType.toUpperCase(Locale.ROOT);
        ScoringStrategy strategy = strategies.get(key);
        if (strategy == null) {
            throw new UnsupportedJobTypeException("No scoring strategy for job type '" + jobType
                    + "'. Supported: " + strategies.keySet());
        }
        return strategy;
    }

    // ------------------------------------------------------------------ queries

    @Transactional(readOnly = true)
    public List<MatchResultResponse> findResults(Long jobId, boolean passedOnly) {
        List<MatchResult> source = jobId == null
                ? matchResultRepository.findAll()
                : matchResultRepository.findByJobIdOrderByFinalScoreDesc(jobId);

        return source.stream()
                .filter(m -> !passedOnly || m.getPassed())
                .sorted(Comparator.comparing(MatchResult::getJobId).thenComparing(BY_SCORE_DESC))
                .map(MatchResultResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobRankingSummary> buildSummaries() {
        return summarize(matchResultRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<BestFitResponse> findBestFitPerCandidate() {
        Map<Long, MatchResult> bestByCandidate = matchResultRepository.findAll().stream()
                .collect(Collectors.toMap(
                        MatchResult::getCandidateId,
                        m -> m,
                        BinaryOperator.maxBy(Comparator.comparing(MatchResult::getFinalScore))));

        return bestByCandidate.values().stream()
                .sorted(BY_SCORE_DESC)
                .map(m -> new BestFitResponse(m.getCandidateId(), m.getCandidateName(),
                        m.getJobId(), m.getJobTitle(), m.getFinalScore(), m.getPassed()))
                .toList();
    }

    // ------------------------------------------------------------------ stream helpers

    private EvaluationReport buildReport(int jobCount, int candidateCount, List<MatchResult> results) {
        long passed = results.stream().filter(MatchResult::getPassed).count();
        return new EvaluationReport(jobCount, candidateCount, results.size(), passed, passingGrade,
                summarize(results));
    }

    private List<JobRankingSummary> summarize(Collection<MatchResult> results) {
        Map<Long, List<MatchResult>> byJob = results.stream()
                .collect(Collectors.groupingBy(MatchResult::getJobId, TreeMap::new, Collectors.toList()));

        return byJob.values().stream()
                .map(this::toSummary)
                .toList();
    }

    private JobRankingSummary toSummary(List<MatchResult> jobResults) {
        MatchResult any = jobResults.get(0);

        // filter kandidat yang lolos passing grade, urutkan skor tertinggi
        AtomicInteger position = new AtomicInteger();
        List<RankedCandidate> qualified = jobResults.stream()
                .filter(MatchResult::getPassed)
                .sorted(BY_SCORE_DESC)
                .map(m -> new RankedCandidate(position.incrementAndGet(), m.getCandidateId(),
                        m.getCandidateName(), m.getFinalScore()))
                .toList();

        // flatMap skill yang belum dipenuhi semua kandidat -> frekuensi per skill (paling sering dulu)
        Map<String, Long> missingFrequency = jobResults.stream()
                .flatMap(m -> m.getMissingSkillList().stream())
                .collect(Collectors.groupingBy(skill -> skill, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));

        var stats = jobResults.stream()
                .mapToDouble(MatchResult::getFinalScore)
                .summaryStatistics();

        return new JobRankingSummary(
                any.getJobId(),
                any.getJobTitle(),
                any.getStrategyUsed(),
                stats.getCount(),
                qualified.size(),
                Math.round(stats.getAverage() * 100.0) / 100.0,
                stats.getMax(),
                qualified,
                missingFrequency);
    }
}
