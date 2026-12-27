package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.JobResponse;
import com.example.Pipelinepulse.dto.SkillResponse;
import com.example.Pipelinepulse.service.JobService;
import com.example.Pipelinepulse.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final SkillService skillService;
    private final JobService jobService;

    @GetMapping("/skills")
    public List<SkillResponse> getSkills() {
        return skillService.getAll();
    }

    @GetMapping("/jobs")
    public List<JobResponse> getOpenJobs() {
        return jobService.getOpenJobs();
    }

    @GetMapping("/jobs/{id}")
    public JobResponse getOpenJob(@PathVariable Long id) {
        return jobService.getOpenJob(id);
    }
}
