package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record JobRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title is too long") String title,
        @NotBlank(message = "Description is required")
        @Size(max = 10000, message = "Description is too long") String description,
        @NotBlank(message = "Location is required")
        @Size(max = 100, message = "Location is too long") String location,
        @NotNull(message = "Skills are required") List<Long> skillIds) {
}
