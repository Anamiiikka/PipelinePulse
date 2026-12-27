package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.AttentionResponse;
import com.example.Pipelinepulse.service.AttentionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attention")
@RequiredArgsConstructor
public class AttentionController {

    private final AttentionService attentionService;

    @GetMapping
    public List<AttentionResponse> getAll() {
        return attentionService.getAll();
    }
}
