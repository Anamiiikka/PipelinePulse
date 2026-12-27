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
    private String status;
    private Instant createdAt;
    private MyInterviewResponse nextInterview;

    public static MyApplicationResponse from(Application application, String status,
                                             MyInterviewResponse nextInterview) {
        return new MyApplicationResponse(application.getId(), application.getJob().getId(),
                application.getJob().getTitle(), application.getJob().getLocation(), status,
                application.getCreatedAt(), nextInterview);
    }
}
