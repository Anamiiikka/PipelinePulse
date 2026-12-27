package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.CandidatePageResponse;
import com.example.Pipelinepulse.dto.CandidateResponse;
import com.example.Pipelinepulse.dto.ProfileRequest;
import com.example.Pipelinepulse.dto.RegisterRequest;
import com.example.Pipelinepulse.entity.Candidate;
import com.example.Pipelinepulse.entity.Role;
import com.example.Pipelinepulse.entity.Skill;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.CandidateRepository;
import com.example.Pipelinepulse.repository.SkillRepository;
import com.example.Pipelinepulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateService {

    private static final int PAGE_SIZE = 10;

    private final CandidateRepository candidateRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CANDIDATE);
        userRepository.save(user);

        Candidate candidate = new Candidate();
        candidate.setUser(user);
        candidate.setPhone(request.getPhone().trim());
        candidate.setExperienceYears(request.getExperienceYears());
        candidate.setResumeLink(request.getResumeLink());
        candidate.setSkills(findSkills(request.getSkillIds(), request.getNewSkills()));
        candidateRepository.save(candidate);
        return user;
    }

    public CandidateResponse getProfile(User user) {
        return CandidateResponse.from(findByUser(user));
    }

    public CandidateResponse updateProfile(User user, ProfileRequest request) {
        Candidate candidate = findByUser(user);
        candidate.setPhone(request.getPhone().trim());
        candidate.setExperienceYears(request.getExperienceYears());
        candidate.setResumeLink(request.getResumeLink());
        candidate.setSkills(findSkills(request.getSkillIds(), request.getNewSkills()));
        return CandidateResponse.from(candidateRepository.save(candidate));
    }

    public CandidatePageResponse search(String search, Long skillId, int page) {
        PageRequest pageRequest = PageRequest.of(page, PAGE_SIZE, Sort.by("id").descending());
        Page<Candidate> result;
        if (skillId == null) {
            result = candidateRepository.search(search.trim(), pageRequest);
        } else {
            result = candidateRepository.searchWithSkill(search.trim(), skillId, pageRequest);
        }
        List<CandidateResponse> candidates = new ArrayList<>();
        for (Candidate candidate : result.getContent()) {
            candidates.add(CandidateResponse.from(candidate));
        }
        return new CandidatePageResponse(candidates, result.getTotalElements());
    }

    public CandidateResponse getOne(Long id) {
        Candidate candidate = candidateRepository.findById(id).orElse(null);
        if (candidate == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found");
        }
        return CandidateResponse.from(candidate);
    }

    private List<Skill> findSkills(List<Long> skillIds, List<String> newSkills) {
        List<Skill> skills = new ArrayList<>(skillRepository.findAllById(skillIds));
        for (String newSkill : newSkills) {
            String name = newSkill.trim();
            // MySQL ignores upper and lower case here, so "java" finds "Java"
            Skill skill = skillRepository.findByName(name);
            if (skill == null) {
                skill = new Skill();
                skill.setName(name);
                skillRepository.save(skill);
            }
            if (!skills.contains(skill)) {
                skills.add(skill);
            }
        }
        return skills;
    }

    private Candidate findByUser(User user) {
        Candidate candidate = candidateRepository.findByUserId(user.getId()).orElse(null);
        if (candidate == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found");
        }
        return candidate;
    }
}
