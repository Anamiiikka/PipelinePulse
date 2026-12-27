package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.InterviewMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class InterviewRequest {

    @NotBlank(message = "Round is required")
    @Size(max = 100, message = "Round is too long")
    private String round;

    @NotNull(message = "Start time is required")
    private Instant startsAt;

    @NotNull(message = "Length is required")
    private Integer minutes;

    @NotNull(message = "Mode is required")
    private InterviewMode mode;

    @Size(max = 500, message = "Link or address is too long")
    private String meetingPlace;

    @NotNull(message = "Interviewer is required")
    private Long interviewerId;
}

































