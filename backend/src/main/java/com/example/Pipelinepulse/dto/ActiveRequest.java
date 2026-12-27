package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActiveRequest {

    @NotNull(message = "Active is required")
    private Boolean active;
}
