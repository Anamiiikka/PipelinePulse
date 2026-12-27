package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.StageCountResponse;
import com.example.Pipelinepulse.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public List<StageCountResponse> getStageCounts() {
        return dashboardService.getStageCounts();
    }
}
