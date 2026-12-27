package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Job;
import com.example.Pipelinepulse.entity.JobStatus;
import com.example.Pipelinepulse.entity.Skill;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private String title;
    private String description;
    private String location;
    private JobStatus status;
    private Instant createdAt;
    private List<SkillResponse> skills;

    public static JobResponse from(Job job) {
        List<SkillResponse> skills = new ArrayList<>();
        for (Skill skill : job.getSkills()) {
            skills.add(SkillResponse.from(skill));
        }
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getLocation(),
                job.getStatus(), job.getCreatedAt(), skills);
    }
}
