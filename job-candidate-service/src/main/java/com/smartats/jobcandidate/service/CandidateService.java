package com.smartats.jobcandidate.service;

import com.smartats.jobcandidate.dto.CandidateRequest;
import com.smartats.jobcandidate.dto.CandidateResponse;
import com.smartats.jobcandidate.entity.Candidate;
import com.smartats.jobcandidate.exception.ResourceNotFoundException;
import com.smartats.jobcandidate.repository.CandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> getAllCandidates() {
        return candidateRepository.findAll().stream()
                .map(CandidateResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidateResponse getCandidateById(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + id));
        return CandidateResponse.fromEntity(candidate);
    }

    @Transactional
    public CandidateResponse createCandidate(CandidateRequest request) {
        Candidate candidate = new Candidate(
                request.name().trim(),
                request.expectedSalary(),
                request.yearsOfExperience(),
                normalizeSkills(request.skills())
        );
        return CandidateResponse.fromEntity(candidateRepository.save(candidate));
    }

    @Transactional
    public CandidateResponse updateCandidate(Long id, CandidateRequest request) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + id));

        candidate.setName(request.name().trim());
        candidate.setExpectedSalary(request.expectedSalary());
        candidate.setYearsOfExperience(request.yearsOfExperience());
        candidate.setSkills(normalizeSkills(request.skills()));

        return CandidateResponse.fromEntity(candidateRepository.save(candidate));
    }

    @Transactional
    public void deleteCandidate(Long id) {
        if (!candidateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidate not found with id: " + id);
        }
        candidateRepository.deleteById(id);
    }

    private List<String> normalizeSkills(List<String> skills) {
        return skills.stream()
                .map(String::trim)
                .distinct()
                .toList();
    }
}
