package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    Optional<Candidate> findByUserId(Long userId);

    @Query("select c from Candidate c where c.user.name like %:search% or c.user.email like %:search%")
    Page<Candidate> search(String search, Pageable pageable);

    @Query("select c from Candidate c join c.skills s where s.id = :skillId "
            + "and (c.user.name like %:search% or c.user.email like %:search%)")
    Page<Candidate> searchWithSkill(String search, Long skillId, Pageable pageable);
}
