package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.CandidateUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CandidateUpdateRepository extends JpaRepository<CandidateUpdate, Long> {

    @Query("select u from CandidateUpdate u where u.application.id = :applicationId order by u.createdAt desc")
    List<CandidateUpdate> findForApplication(Long applicationId);

    @Query("select u from CandidateUpdate u where u.application.candidate.user.id = :userId order by u.createdAt desc")
    List<CandidateUpdate> findForUser(Long userId);

    @Query("select u from CandidateUpdate u where u.application.candidate.user.id = :userId and u.seenAt is null")
    List<CandidateUpdate> findUnseen(Long userId);

    @Query("select count(u) from CandidateUpdate u where u.application.candidate.user.id = :userId and u.seenAt is null")
    long countUnseen(Long userId);
}

















