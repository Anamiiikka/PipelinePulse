package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.CandidateUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateUpdateRepository extends JpaRepository<CandidateUpdate, Long> {

    List<CandidateUpdate> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);

    List<CandidateUpdate> findByApplicationCandidateUserIdOrderByCreatedAtDesc(Long userId);

    List<CandidateUpdate> findByApplicationCandidateUserIdAndSeenAtIsNull(Long userId);

    long countByApplicationCandidateUserIdAndSeenAtIsNull(Long userId);
}

















