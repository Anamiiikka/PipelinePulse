package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Job;
import com.example.Pipelinepulse.entity.JobStatus;
import com.example.Pipelinepulse.entity.Skill;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public record JobResponse(Long id, String title, String description, String location,
                          JobStatus status, Instant createdAt, List<SkillResponse> skills) {

    public static JobResponse from(Job job) {
        List<SkillResponse> skills = new ArrayList<>();
        for (Skill skill : job.getSkills()) {
            skills.add(SkillResponse.from(skill));
        }
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getLocation(),
                job.getStatus(), job.getCreatedAt(), skills);
    }
}
