package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Stage;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StageRequest {

    @NotNull(message = "Stage is required")
    private Stage stage;

    @Size(max = 255, message = "Reason is too long")
    private String reason;
}
