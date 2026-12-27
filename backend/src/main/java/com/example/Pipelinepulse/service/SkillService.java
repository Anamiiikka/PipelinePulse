package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.SkillRequest;
import com.example.Pipelinepulse.dto.SkillResponse;
import com.example.Pipelinepulse.entity.Skill;
import com.example.Pipelinepulse.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;

    public List<SkillResponse> getAll() {
        List<SkillResponse> result = new ArrayList<>();
        for (Skill skill : skillRepository.findAllByOrderByName()) {
            result.add(SkillResponse.from(skill));
        }
        return result;
    }

    public SkillResponse create(SkillRequest request) {
        String name = request.getName().trim();
        if (skillRepository.existsByName(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This skill already exists");
        }
        Skill skill = new Skill();
        skill.setName(name);
        return SkillResponse.from(skillRepository.save(skill));
    }
}
