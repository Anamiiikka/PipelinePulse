package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    @Query("select a from Activity a where a.application.id = :applicationId order by a.createdAt desc")
    List<Activity> findForApplication(Long applicationId);
}
