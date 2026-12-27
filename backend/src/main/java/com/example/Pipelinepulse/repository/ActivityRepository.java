package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}
