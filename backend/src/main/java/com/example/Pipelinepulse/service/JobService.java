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

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;

    public List<JobResponse> getAll() {
        return jobRepository.findAllByOrderByCreatedAtDesc().stream().map(JobResponse::from).toList();
    }

    public JobResponse getOne(Long id) {
        return JobResponse.from(findJob(id));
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
        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setLocation(request.location().trim());
        job.setSkills(skillRepository.findAllById(request.skillIds()));
    }

    private Job findJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }
}
