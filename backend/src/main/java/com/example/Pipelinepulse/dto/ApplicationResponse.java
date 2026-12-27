package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Application;
import com.example.Pipelinepulse.entity.Stage;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class ApplicationResponse {

    private Long id;
    private String candidateName;
    private String jobTitle;
    private Stage stage;
    private Instant stageEnteredAt;
    private Instant createdAt;

    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(application.getId(), application.getCandidate().getUser().getName(),
                application.getJob().getTitle(), application.getCurrentStage(),
                application.getStageEnteredAt(), application.getCreatedAt());
    }
}
