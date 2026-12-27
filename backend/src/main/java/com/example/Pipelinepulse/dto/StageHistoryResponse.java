package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.StageHistory;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class StageHistoryResponse {

    private Long id;
    private Stage fromStage;
    private Stage toStage;
    private String reason;
    private Instant changedAt;
    private String changedBy;

    public static StageHistoryResponse from(StageHistory history) {
        return new StageHistoryResponse(history.getId(), history.getFromStage(), history.getToStage(),
                history.getReason(), history.getChangedAt(), history.getChangedBy().getName());
    }
}
