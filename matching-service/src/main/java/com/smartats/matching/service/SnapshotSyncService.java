package com.smartats.matching.service;

import com.smartats.matching.client.CandidateDto;
import com.smartats.matching.client.JobDto;
import com.smartats.matching.entity.CandidateSnapshot;
import com.smartats.matching.entity.JobSnapshot;
import com.smartats.matching.repository.CandidateSnapshotRepository;
import com.smartats.matching.repository.JobSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SnapshotSyncService {

    private final JobSnapshotRepository jobSnapshotRepository;
    private final CandidateSnapshotRepository candidateSnapshotRepository;

    public SnapshotSyncService(JobSnapshotRepository jobSnapshotRepository,
                               CandidateSnapshotRepository candidateSnapshotRepository) {
        this.jobSnapshotRepository = jobSnapshotRepository;
        this.candidateSnapshotRepository = candidateSnapshotRepository;
    }

    @Transactional
    public void replaceAll(List<JobDto> jobs, List<CandidateDto> candidates) {
        jobSnapshotRepository.deleteAll();
        candidateSnapshotRepository.deleteAll();
        jobSnapshotRepository.flush();
        candidateSnapshotRepository.flush();

        jobSnapshotRepository.saveAll(jobs.stream().map(SnapshotSyncService::toSnapshot).toList());
        candidateSnapshotRepository.saveAll(candidates.stream().map(SnapshotSyncService::toSnapshot).toList());
    }

    @Transactional
    public void replaceJobAndCandidates(JobDto job, List<CandidateDto> candidates) {
        jobSnapshotRepository.findById(job.id()).ifPresent(existing -> {
            jobSnapshotRepository.delete(existing);
            jobSnapshotRepository.flush();
        });
        candidateSnapshotRepository.deleteAll();
        candidateSnapshotRepository.flush();

        jobSnapshotRepository.save(toSnapshot(job));
        candidateSnapshotRepository.saveAll(candidates.stream().map(SnapshotSyncService::toSnapshot).toList());
    }

    private static JobSnapshot toSnapshot(JobDto j) {
        return new JobSnapshot(j.id(), j.title(), j.jobType(), j.maxSalaryBudget(), j.minYears(), j.requiredSkills());
    }

    private static CandidateSnapshot toSnapshot(CandidateDto c) {
        return new CandidateSnapshot(c.id(), c.name(), c.expectedSalary(), c.years(), c.skills());
    }
}
