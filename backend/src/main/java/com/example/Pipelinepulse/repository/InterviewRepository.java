package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Interview;
import com.example.Pipelinepulse.entity.InterviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    @Query("select i from Interview i where i.application.id = :applicationId order by i.scheduledAt desc")
    List<Interview> findForApplication(Long applicationId);

    @Query("select i from Interview i where i.status = :status and i.endsAt > :time order by i.scheduledAt")
    List<Interview> findUpcoming(InterviewStatus status, Instant time);

    @Query("select i from Interview i where i.status = :status and i.endsAt <= :time order by i.endsAt")
    List<Interview> findFinished(InterviewStatus status, Instant time);

    @Query("select i from Interview i where i.application.id = :applicationId and i.status = :status "
            + "and i.endsAt > :time order by i.scheduledAt")
    List<Interview> findUpcomingForApplication(Long applicationId, InterviewStatus status, Instant time);

    @Query("select i from Interview i where i.interviewer.id = :interviewerId and i.status = :status "
            + "and i.scheduledAt < :end and i.endsAt > :start and i.id <> :ownId")
    List<Interview> findInterviewerClashes(Long interviewerId, InterviewStatus status,
                                           Instant start, Instant end, Long ownId);

    @Query("select i from Interview i where i.application.candidate.id = :candidateId and i.status = :status "
            + "and i.scheduledAt < :end and i.endsAt > :start and i.id <> :ownId")
    List<Interview> findCandidateClashes(Long candidateId, InterviewStatus status,
                                         Instant start, Instant end, Long ownId);
}
