package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Job;
import com.example.Pipelinepulse.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findAllByOrderByCreatedAtDesc();

    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);
}
