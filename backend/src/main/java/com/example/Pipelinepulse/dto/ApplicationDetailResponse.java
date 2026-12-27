package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Application;
import com.example.Pipelinepulse.entity.Stage;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class ApplicationDetailResponse {

    private Long id;
    private Stage stage;
    private Instant stageEnteredAt;
    private String coverNote;
    private Instant createdAt;
    private CandidateResponse candidate;
    private JobResponse job;

    public static ApplicationDetailResponse from(Application application) {
        return new ApplicationDetailResponse(application.getId(), application.getCurrentStage(),
                application.getStageEnteredAt(), application.getCoverNote(), application.getCreatedAt(),
                CandidateResponse.from(application.getCandidate()), JobResponse.from(application.getJob()));
    }
}



























