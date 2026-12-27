package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.NotNull;

public record ActiveRequest(@NotNull(message = "Active is required") Boolean active) {
}
