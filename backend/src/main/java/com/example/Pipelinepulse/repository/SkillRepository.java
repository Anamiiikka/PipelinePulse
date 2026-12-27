package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findAllByOrderByName();

    Skill findByName(String name);

    boolean existsByName(String name);
}
