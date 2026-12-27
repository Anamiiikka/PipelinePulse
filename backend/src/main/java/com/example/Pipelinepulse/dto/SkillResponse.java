package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Skill;

public record SkillResponse(Long id, String name) {

    public static SkillResponse from(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getName());
    }
}
