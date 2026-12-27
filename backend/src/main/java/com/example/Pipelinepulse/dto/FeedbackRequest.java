package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Recommendation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeedbackRequest {

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be 1 to 5")
    @Max(value = 5, message = "Rating must be 1 to 5")
    private Integer rating;

    @NotNull(message = "Recommendation is required")
    private Recommendation recommendation;

    @Size(max = 2000, message = "Comments are too long")
    private String comments;
}
