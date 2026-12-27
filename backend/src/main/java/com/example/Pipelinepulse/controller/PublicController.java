package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.SkillResponse;
import com.example.Pipelinepulse.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final SkillService skillService;

    @GetMapping("/skills")
    public List<SkillResponse> getSkills() {
        return skillService.getAll();
    }
}
