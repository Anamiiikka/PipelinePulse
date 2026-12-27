package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.StageCountResponse;
import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ApplicationRepository applicationRepository;

    public List<StageCountResponse> getStageCounts() {
        List<StageCountResponse> result = new ArrayList<>();
        for (Stage stage : Stage.values()) {
            result.add(new StageCountResponse(stage, applicationRepository.countByCurrentStage(stage)));
        }
        return result;
    }
}
