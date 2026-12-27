package com.example.Pipelinepulse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "candidate_updates")
@Getter
@Setter
public class CandidateUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "application_id")
    private Application application;

    @Enumerated(EnumType.STRING)
    private UpdateType type;

    private String message;

    private Instant seenAt;

    private Instant createdAt;
}
