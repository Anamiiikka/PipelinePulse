package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Candidate;
import com.example.Pipelinepulse.entity.Skill;
import com.example.Pipelinepulse.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public class CandidateResponse {

    private Long id;
    private Long userId;
    private String name;
    private String email;
    private boolean active;
    private String phone;
    private int experienceYears;
    private String resumeLink;
    private List<SkillResponse> skills;

    public static CandidateResponse from(Candidate candidate) {
        List<SkillResponse> skills = new ArrayList<>();
        for (Skill skill : candidate.getSkills()) {
            skills.add(SkillResponse.from(skill));
        }
        User user = candidate.getUser();
        return new CandidateResponse(candidate.getId(), user.getId(), user.getName(), user.getEmail(),
                user.isActive(), candidate.getPhone(), candidate.getExperienceYears(),
                candidate.getResumeLink(), skills);
    }
}
