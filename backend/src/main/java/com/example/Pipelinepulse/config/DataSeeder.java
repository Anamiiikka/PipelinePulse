package com.example.Pipelinepulse.config;

import com.example.Pipelinepulse.entity.Role;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedStaff();
    }

    private void seedStaff() {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        createUser("Admin", "admin@pipelinepulse.com", "Admin@123", Role.ADMIN);
        createUser("Ravi Kumar", "ravi@pipelinepulse.com", "Recruiter@123", Role.RECRUITER);
        createUser("Neha Sharma", "neha@pipelinepulse.com", "Recruiter@123", Role.RECRUITER);
    }

    private void createUser(String name, String email, String password, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
    }
}
