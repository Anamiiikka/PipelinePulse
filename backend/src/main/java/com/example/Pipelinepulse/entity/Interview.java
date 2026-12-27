package com.example.Pipelinepulse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "interviews")
@Getter
@Setter
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "application_id")
    private Application application;

    private String round;

    private Instant scheduledAt;

    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    private InterviewMode mode;

    private String meetingPlace;

    @ManyToOne
    @JoinColumn(name = "interviewer_id")
    private User interviewer;

    @Enumerated(EnumType.STRING)
    private InterviewStatus status = InterviewStatus.SCHEDULED;

    private Integer rating;

    @Enumerated(EnumType.STRING)
    private Recommendation recommendation;

    private String comments;
}
