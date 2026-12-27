package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.StageLimitRequest;
import com.example.Pipelinepulse.dto.StageLimitResponse;
import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.service.StageLimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stage-limits")
@RequiredArgsConstructor
public class StageLimitController {

    private final StageLimitService stageLimitService;

    @GetMapping
    public List<StageLimitResponse> getAll() {
        return stageLimitService.getAll();
    }

    @PutMapping("/{stage}")
    public StageLimitResponse update(@PathVariable Stage stage, @Valid @RequestBody StageLimitRequest request) {
        return stageLimitService.update(stage, request.getMaxDays());
    }
}
