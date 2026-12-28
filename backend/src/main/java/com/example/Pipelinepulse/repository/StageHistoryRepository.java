package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.StageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StageHistoryRepository extends JpaRepository<StageHistory, Long> {

    @Query("select h from StageHistory h where h.application.id = :applicationId order by h.changedAt desc")
    List<StageHistory> findNewestFirst(Long applicationId);

    @Query("select h from StageHistory h where h.application.id = :applicationId order by h.changedAt")
    List<StageHistory> findOldestFirst(Long applicationId);
}
