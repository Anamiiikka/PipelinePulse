package com.example.Pipelinepulse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthFilter authFilter) throws Exception {
        http.csrf(csrf -> csrf.disable());

    
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        
        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/api/auth/register", "/api/auth/login", "/api/auth/logout").permitAll();
            auth.requestMatchers("/api/public/**").permitAll();
            auth.requestMatchers("/api/auth/me").authenticated();
            auth.requestMatchers("/api/candidate/**").hasAuthority("CANDIDATE");
            auth.requestMatchers("/api/users/**").hasAuthority("ADMIN");
            auth.requestMatchers("/api/**").hasAnyAuthority("ADMIN", "RECRUITER");
            auth.anyRequest().permitAll();
        });

    
        http.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

        
        http.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
