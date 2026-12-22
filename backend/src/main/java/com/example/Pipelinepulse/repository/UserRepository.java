package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Role;
import com.example.Pipelinepulse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByRole(Role role);
}
