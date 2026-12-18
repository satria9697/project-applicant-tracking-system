package com.smartats.jobcandidate.service;

import com.smartats.jobcandidate.dto.JobRequest;
import com.smartats.jobcandidate.dto.JobResponse;
import com.smartats.jobcandidate.entity.Job;
import com.smartats.jobcandidate.entity.JobType;
import com.smartats.jobcandidate.exception.ResourceNotFoundException;
import com.smartats.jobcandidate.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(JobResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        return JobResponse.fromEntity(job);
    }

    @Transactional
    public JobResponse createJob(JobRequest request) {
        int defaultMinYears = request.jobType() == JobType.SPECIALIST ? 4 : 0;
        int minYears = request.minYearsExperience() != null ? request.minYearsExperience() : defaultMinYears;

        Job job = new Job(
                request.title().trim(),
                request.jobType(),
                request.maxSalaryBudget(),
                minYears,
                normalizeSkills(request.requiredSkills())
        );
        return JobResponse.fromEntity(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));

        int minYears = request.minYearsExperience() != null
                ? request.minYearsExperience()
                : job.getMinYearsExperience();

        job.setTitle(request.title().trim());
        job.setJobType(request.jobType());
        job.setMaxSalaryBudget(request.maxSalaryBudget());
        job.setMinYearsExperience(minYears);
        job.setRequiredSkills(normalizeSkills(request.requiredSkills()));

        return JobResponse.fromEntity(jobRepository.save(job));
    }

    @Transactional
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job not found with id: " + id);
        }
        jobRepository.deleteById(id);
    }

    private List<String> normalizeSkills(List<String> skills) {
        return skills.stream()
                .map(String::trim)
                .distinct()
                .toList();
    }
}
