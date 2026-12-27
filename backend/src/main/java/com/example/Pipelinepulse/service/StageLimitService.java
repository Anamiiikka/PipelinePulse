package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.StageLimitResponse;
import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.StageLimit;
import com.example.Pipelinepulse.repository.StageLimitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StageLimitService {

    private final StageLimitRepository stageLimitRepository;

    public List<StageLimitResponse> getAll() {
        List<StageLimitResponse> result = new ArrayList<>();
        for (Stage stage : Stage.values()) {
            StageLimit limit = stageLimitRepository.findById(stage).orElse(null);
            if (limit != null) {
                result.add(StageLimitResponse.from(limit));
            }
        }
        return result;
    }

    public StageLimitResponse update(Stage stage, int maxDays) {
        StageLimit limit = stageLimitRepository.findById(stage).orElse(null);
        if (limit == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This stage has no limit");
        }
        limit.setMaxDays(maxDays);
        return StageLimitResponse.from(stageLimitRepository.save(limit));
    }
}
