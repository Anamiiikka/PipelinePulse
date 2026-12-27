package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Stage;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class AttentionResponse {

    private Long applicationId;
    private String candidateName;
    private String jobTitle;
    private Stage stage;
    private int maxDays;
    private Instant dueAt;
    private long daysOver;
}
