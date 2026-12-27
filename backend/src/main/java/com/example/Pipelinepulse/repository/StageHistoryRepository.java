package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.StageHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StageHistoryRepository extends JpaRepository<StageHistory, Long> {

    List<StageHistory> findByApplicationIdOrderByChangedAtDesc(Long applicationId);

    List<StageHistory> findByApplicationIdOrderByChangedAt(Long applicationId);
}
