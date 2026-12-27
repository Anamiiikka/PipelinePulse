package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Application;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class MyApplicationResponse {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private String location;
    private Instant createdAt;

    public static MyApplicationResponse from(Application application) {
        return new MyApplicationResponse(application.getId(), application.getJob().getId(),
                application.getJob().getTitle(), application.getJob().getLocation(), application.getCreatedAt());
    }
}
