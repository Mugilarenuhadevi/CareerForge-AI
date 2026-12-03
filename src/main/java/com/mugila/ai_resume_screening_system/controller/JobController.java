package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.model.Job;
import com.mugila.ai_resume_screening_system.repository.JobRepository;
import com.mugila.ai_resume_screening_system.service.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/job")
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;
    private final JobRepository jobRepository;

    public JobController(
            JobService jobService,
            JobRepository jobRepository) {

        this.jobService = jobService;
        this.jobRepository = jobRepository;
    }

    // Any logged-in user can browse jobs
    @GetMapping("/all")
    public List<Job> getAllJobs() {
        return jobService.getAllJobs();
    }

    @GetMapping("/latest")
    public ResponseEntity<?> getLatestJob() {

        List<Job> jobs = jobService.getAllJobs();

        if (jobs == null || jobs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(jobs.get(jobs.size() - 1));
    }

    @GetMapping("/company/{company}")
    public List<Job> getByCompany(
            @PathVariable String company) {

        return jobRepository.findByCompany(company);
    }

    /*
     * HR only - enforced in SecurityConfig (hasRole HR) using the JWT.
     * "/job/create" is an alias for older documentation.
     * The old "role" request header is NOT trusted any more.
     */
    @PostMapping({"/add", "/create"})
    public ResponseEntity<Job> addJob(
            @RequestBody Job job) {

        if (job.getJobTitle() == null || job.getJobTitle().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Job title is required");
        }

        if (job.getCompany() == null || job.getCompany().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Company is required");
        }

        if (job.getRequiredSkills() == null
                || job.getRequiredSkills().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Required skills are required");
        }

        if (job.getMinimumScore() != null
                && (job.getMinimumScore() < 0 || job.getMinimumScore() > 100)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum score must be between 0 and 100");
        }

        job.setId(null); // never overwrite an existing job

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(jobRepository.save(job));
    }
}
