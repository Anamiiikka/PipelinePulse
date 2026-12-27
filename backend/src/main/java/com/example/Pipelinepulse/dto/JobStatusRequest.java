package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.JobStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobStatusRequest {

    @NotNull(message = "Status is required")
    private JobStatus status;
}
