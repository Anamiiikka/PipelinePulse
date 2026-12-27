package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Interview;
import com.example.Pipelinepulse.entity.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByApplicationIdOrderByScheduledAtDesc(Long applicationId);

    List<Interview> findByStatusAndEndsAtAfterOrderByScheduledAt(InterviewStatus status, Instant time);

    List<Interview> findByStatusAndEndsAtLessThanEqualOrderByEndsAt(InterviewStatus status, Instant time);

    Optional<Interview> findFirstByApplicationIdAndStatusAndEndsAtAfterOrderByScheduledAt(
            Long applicationId, InterviewStatus status, Instant time);

    Optional<Interview> findFirstByInterviewerIdAndStatusAndScheduledAtLessThanAndEndsAtGreaterThanAndIdNot(
            Long interviewerId, InterviewStatus status, Instant end, Instant start, Long id);

    Optional<Interview> findFirstByApplicationCandidateIdAndStatusAndScheduledAtLessThanAndEndsAtGreaterThanAndIdNot(
            Long candidateId, InterviewStatus status, Instant end, Instant start, Long id);
}
