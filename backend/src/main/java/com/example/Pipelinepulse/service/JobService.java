package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.JobRequest;
import com.example.Pipelinepulse.dto.JobResponse;
import com.example.Pipelinepulse.entity.Job;
import com.example.Pipelinepulse.entity.JobStatus;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.JobRepository;
import com.example.Pipelinepulse.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;

    public List<JobResponse> getAll() {
        List<JobResponse> result = new ArrayList<>();
        for (Job job : jobRepository.findAllByOrderByCreatedAtDesc()) {
            result.add(JobResponse.from(job));
        }
        return result;
    }

    public JobResponse getOne(Long id) {
        return JobResponse.from(findJob(id));
    }

    public List<JobResponse> getOpenJobs() {
        List<JobResponse> result = new ArrayList<>();
        for (Job job : jobRepository.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN)) {
            result.add(JobResponse.from(job));
        }
        return result;
    }

    public JobResponse getOpenJob(Long id) {
        Job job = findJob(id);
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This job is closed");
        }
        return JobResponse.from(job);
    }

    public JobResponse create(JobRequest request, User user) {
        Job job = new Job();
        job.setCreatedBy(user);
        copyFields(request, job);
        return JobResponse.from(jobRepository.save(job));
    }

    public JobResponse update(Long id, JobRequest request) {
        Job job = findJob(id);
        copyFields(request, job);
        return JobResponse.from(jobRepository.save(job));
    }

    public JobResponse changeStatus(Long id, JobStatus status) {
        Job job = findJob(id);
        job.setStatus(status);
        return JobResponse.from(jobRepository.save(job));
    }

    private void copyFields(JobRequest request, Job job) {
        job.setTitle(request.getTitle().trim());
        job.setDescription(request.getDescription().trim());
        job.setLocation(request.getLocation().trim());
        job.setSkills(skillRepository.findAllById(request.getSkillIds()));
    }

    private Job findJob(Long id) {
        Job job = jobRepository.findById(id).orElse(null);
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }
        return job;
    }
}
