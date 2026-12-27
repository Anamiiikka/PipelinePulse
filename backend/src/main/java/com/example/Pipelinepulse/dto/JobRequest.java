package com.example.Pipelinepulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class JobRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title is too long")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 10000, message = "Description is too long")
    private String description;

    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location is too long")
    private String location;

    @NotNull(message = "Skills are required")
    private List<@NotNull(message = "Skill is not valid") Long> skillIds;
}
