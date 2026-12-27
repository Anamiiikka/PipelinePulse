package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.ActivityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityRequest {

    @NotNull(message = "Type is required")
    private ActivityType type;

    @NotBlank(message = "Text is required")
    @Size(max = 2000, message = "Text is too long")
    private String text;
}
