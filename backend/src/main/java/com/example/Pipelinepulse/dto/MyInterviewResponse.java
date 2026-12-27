package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Interview;
import com.example.Pipelinepulse.entity.InterviewMode;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class MyInterviewResponse {

    private String round;
    private Instant startsAt;
    private Instant endsAt;
    private InterviewMode mode;
    private String meetingPlace;

    public static MyInterviewResponse from(Interview interview) {
        return new MyInterviewResponse(interview.getRound(), interview.getScheduledAt(), interview.getEndsAt(),
                interview.getMode(), interview.getMeetingPlace());
    }
}
