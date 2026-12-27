package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplyRequest {

    @NotNull(message = "Job is required")
    private Long jobId;

    @Size(max = 1000, message = "Cover note can be up to 1000 characters")
    private String coverNote;
}
