package com.example.Pipelinepulse.controller;

import com.example.Pipelinepulse.dto.ApplicationResponse;
import com.example.Pipelinepulse.dto.CandidatePageResponse;
import com.example.Pipelinepulse.dto.CandidateResponse;
import com.example.Pipelinepulse.service.ApplicationService;
import com.example.Pipelinepulse.service.CandidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;
    private final ApplicationService applicationService;

    @GetMapping
    public CandidatePageResponse search(@RequestParam(defaultValue = "") String search,
                                        @RequestParam(required = false) Long skillId,
                                        @RequestParam(defaultValue = "0") int page) {
        return candidateService.search(search, skillId, page);
    }

    @GetMapping("/{id}")
    public CandidateResponse getOne(@PathVariable Long id) {
        return candidateService.getOne(id);
    }

    @GetMapping("/{id}/applications")
    public List<ApplicationResponse> getApplications(@PathVariable Long id) {
        return applicationService.getByCandidate(id);
    }
}
