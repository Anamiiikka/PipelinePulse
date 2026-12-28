package com.example.Pipelinepulse.repository;

import com.example.Pipelinepulse.entity.Role;
import com.example.Pipelinepulse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<User> findByRoleOrderByName(Role role);

    @Query("select u from User u where u.active = true and u.role <> :role order by u.name")
    List<User> findActiveWithoutRole(Role role);
}
