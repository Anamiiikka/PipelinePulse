package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Job;
import com.example.Pipelinepulse.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("select j from Job j order by j.createdAt desc")
    List<Job> findNewestFirst();

    @Query("select j from Job j where j.status = :status order by j.createdAt desc")
    List<Job> findWithStatus(JobStatus status);
}
