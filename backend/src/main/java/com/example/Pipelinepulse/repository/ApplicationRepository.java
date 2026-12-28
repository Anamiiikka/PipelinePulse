package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Application;
import com.example.Pipelinepulse.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    @Query("select a from Application a where a.candidate.id = :candidateId order by a.createdAt desc")
    List<Application> findForCandidate(Long candidateId);

    @Query("select a from Application a where a.currentStage = :stage and a.stageEnteredAt < :time")
    List<Application> findWaitingSince(Stage stage, Instant time);

    long countByCurrentStage(Stage stage);

    @Query("select a from Application a where (:jobId is null or a.job.id = :jobId) "
            + "and (:stage is null or a.currentStage = :stage) order by a.createdAt desc")
    List<Application> search(Long jobId, Stage stage);
}
