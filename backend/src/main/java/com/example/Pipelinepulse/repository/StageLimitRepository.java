package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.StageLimit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StageLimitRepository extends JpaRepository<StageLimit, Stage> {
}
