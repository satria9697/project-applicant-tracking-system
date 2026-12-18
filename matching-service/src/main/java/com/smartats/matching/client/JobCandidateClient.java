package com.smartats.matching.client;

import com.smartats.matching.exception.RemoteServiceException;
import com.smartats.matching.exception.ResourceNotFoundException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.function.Supplier;


@Component
public class JobCandidateClient {

    private final RestClient restClient;

    public JobCandidateClient(RestClient jobCandidateRestClient) {
        this.restClient = jobCandidateRestClient;
    }

    public List<JobDto> fetchJobs() {
        return call("fetch jobs", () -> restClient.get()
                .uri("/api/jobs")
                .retrieve()
                .body(new ParameterizedTypeReference<List<JobDto>>() {}));
    }

    public JobDto fetchJob(Long jobId) {
        return call("fetch job " + jobId, () -> restClient.get()
                .uri("/api/jobs/{id}", jobId)
                .retrieve()
                .body(JobDto.class));
    }

    public List<CandidateDto> fetchCandidates() {
        return call("fetch candidates", () -> restClient.get()
                .uri("/api/candidates")
                .retrieve()
                .body(new ParameterizedTypeReference<List<CandidateDto>>() {}));
    }

    private <T> T call(String action, Supplier<T> request) {
        try {
            T body = request.get();
            if (body == null) {
                throw new RemoteServiceException("Empty response from job-candidate-service while trying to " + action);
            }
            return body;
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("job-candidate-service returned 404 while trying to " + action);
            }
            throw new RemoteServiceException("job-candidate-service rejected request (" + ex.getStatusCode()
                    + ") while trying to " + action);
        } catch (RestClientException ex) {
            throw new RemoteServiceException("job-candidate-service is unreachable while trying to " + action
                    + ": " + ex.getMessage());
        }
    }
}
