package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class InterviewResponse {

    private Long id;
    private Long applicationId;
    private String candidateName;
    private String jobTitle;
    private String round;
    private Instant startsAt;
    private Instant endsAt;
    private InterviewMode mode;
    private String meetingPlace;
    private Long interviewerId;
    private String interviewerName;
    private InterviewStatus status;
    private Integer rating;
    private Recommendation recommendation;
    private String comments;

    public static InterviewResponse from(Interview interview) {
        Application application = interview.getApplication();
        User interviewer = interview.getInterviewer();
        return new InterviewResponse(interview.getId(), application.getId(),
                application.getCandidate().getUser().getName(), application.getJob().getTitle(),
                interview.getRound(), interview.getScheduledAt(), interview.getEndsAt(), interview.getMode(),
                interview.getMeetingPlace(), interviewer.getId(), interviewer.getName(), interview.getStatus(),
                interview.getRating(), interview.getRecommendation(), interview.getComments());
    }
}
