package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.StageLimit;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StageLimitResponse {

    private Stage stage;
    private int maxDays;

    public static StageLimitResponse from(StageLimit limit) {
        return new StageLimitResponse(limit.getStage(), limit.getMaxDays());
    }
}
