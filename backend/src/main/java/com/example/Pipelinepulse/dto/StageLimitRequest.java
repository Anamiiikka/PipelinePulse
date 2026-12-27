package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StageLimitRequest {

    @NotNull(message = "Days are required")
    @Min(value = 1, message = "Days must be at least 1")
    @Max(value = 365, message = "Days can be up to 365")
    private Integer maxDays;
}
