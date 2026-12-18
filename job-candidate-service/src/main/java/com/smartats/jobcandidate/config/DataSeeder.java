package com.smartats.jobcandidate.config;

import com.smartats.jobcandidate.entity.Candidate;
import com.smartats.jobcandidate.entity.Job;
import com.smartats.jobcandidate.entity.JobType;
import com.smartats.jobcandidate.repository.CandidateRepository;
import com.smartats.jobcandidate.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;

    public DataSeeder(JobRepository jobRepository, CandidateRepository candidateRepository) {
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (jobRepository.count() == 0) {
            jobRepository.saveAll(List.of(
                    new Job("Senior Backend Engineer (Java)", JobType.SPECIALIST, idr(25_000_000), 5,
                            List.of("Java", "Spring Boot", "PostgreSQL", "Microservices", "Docker")),
                    new Job("Data Engineer Specialist", JobType.SPECIALIST, idr(22_000_000), 4,
                            List.of("Python", "SQL", "Apache Spark", "Airflow")),
                    new Job("Junior Fullstack Developer", JobType.JUNIOR, idr(8_000_000), 0,
                            List.of("JavaScript", "React", "Java", "SQL", "Git"))
            ));
        }

        if (candidateRepository.count() == 0) {
            candidateRepository.saveAll(List.of(
                    new Candidate("Andi Pratama", idr(24_000_000), 7,
                            List.of("Java", "Spring Boot", "PostgreSQL", "Microservices", "Docker", "Kubernetes")),
                    new Candidate("Budi Santoso", idr(28_000_000), 6,
                            List.of("Java", "Spring Boot", "MySQL", "Microservices")),
                    new Candidate("Citra Lestari", idr(20_000_000), 5,
                            List.of("Python", "SQL", "Apache Spark", "Airflow", "AWS")),
                    new Candidate("Dewi Anggraini", idr(7_000_000), 1,
                            List.of("JavaScript", "React", "Git", "SQL")),
                    new Candidate("Eko Wijaya", idr(9_500_000), 0,
                            List.of("JavaScript", "Vue", "Git")),
                    new Candidate("Fajar Nugroho", idr(6_500_000), 1,
                            List.of("Java", "SQL", "Git", "React", "JavaScript")),
                    new Candidate("Gita Maharani", idr(18_000_000), 3,
                            List.of("Python", "SQL", "Pandas", "Airflow")),
                    new Candidate("Hendra Kurniawan", idr(15_000_000), 4,
                            List.of("Java", "Spring Boot", "PostgreSQL", "Git"))
            ));
        }

        log.info("Seed data ready: {} jobs, {} candidates", jobRepository.count(), candidateRepository.count());
    }

    private static BigDecimal idr(long amount) {
        return BigDecimal.valueOf(amount);
    }
}
