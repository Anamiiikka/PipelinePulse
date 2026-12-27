package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.JobStatus;
import jakarta.validation.constraints.NotNull;

public record JobStatusRequest(@NotNull(message = "Status is required") JobStatus status) {
}
