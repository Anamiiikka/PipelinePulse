package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Activity;
import com.example.Pipelinepulse.entity.ActivityType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class ActivityResponse {

    private Long id;
    private ActivityType type;
    private String text;
    private String createdBy;
    private Instant createdAt;

    public static ActivityResponse from(Activity activity) {
        return new ActivityResponse(activity.getId(), activity.getType(), activity.getText(),
                activity.getCreatedBy().getName(), activity.getCreatedAt());
    }
}
