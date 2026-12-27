package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.CandidateUpdate;
import com.example.Pipelinepulse.entity.UpdateType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class CandidateUpdateResponse {

    private Long id;
    private UpdateType type;
    private String message;
    private Instant seenAt;
    private Instant createdAt;

    public static CandidateUpdateResponse from(CandidateUpdate update) {
        return new CandidateUpdateResponse(update.getId(), update.getType(), update.getMessage(),
                update.getSeenAt(), update.getCreatedAt());
    }
}
