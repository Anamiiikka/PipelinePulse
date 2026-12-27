package com.example.Pipelinepulse.config;

import com.example.Pipelinepulse.entity.*;
import com.example.Pipelinepulse.repository.*;
import com.example.Pipelinepulse.service.CandidateUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final ApplicationRepository applicationRepository;
    private final StageHistoryRepository stageHistoryRepository;
    private final InterviewRepository interviewRepository;
    private final CandidateUpdateRepository candidateUpdateRepository;
    private final CandidateUpdateService candidateUpdateService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedStaff();
        seedJobs();
        seedCandidates();
        seedApplications();
        seedUpdates();
        seedInterviews();
    }

    private void seedStaff() {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        createUser("Admin", "admin@pipelinepulse.com", passwordEncoder.encode("Admin@123"), Role.ADMIN);
        createUser("Ravi Kumar", "ravi@pipelinepulse.com", passwordEncoder.encode("Recruiter@123"), Role.RECRUITER);
        createUser("Neha Sharma", "neha@pipelinepulse.com", passwordEncoder.encode("Recruiter@123"), Role.RECRUITER);
    }

    private void seedJobs() {
        if (jobRepository.count() > 0) {
            return;
        }
        String[] names = {"Java", "Spring Boot", "MySQL", "JavaScript", "Vue", "React", "HTML", "CSS",
                "Python", "Docker", "AWS", "Git", "Testing", "Communication", "Excel"};
        for (String name : names) {
            if (!skillRepository.existsByName(name)) {
                Skill skill = new Skill();
                skill.setName(name);
                skillRepository.save(skill);
            }
        }
        createJob("Backend Developer", "Build and maintain REST APIs for our products.", "Pune",
                JobStatus.OPEN, "Java", "Spring Boot", "MySQL");
        createJob("Frontend Developer", "Build the web pages our customers use every day.", "Bengaluru",
                JobStatus.OPEN, "JavaScript", "Vue", "CSS");
        createJob("QA Engineer", "Test new features and report bugs before each release.", "Remote",
                JobStatus.OPEN, "Testing", "Git", "Communication");
        createJob("DevOps Engineer", "Look after our servers and deployments.", "Hyderabad",
                JobStatus.OPEN, "Docker", "AWS", "Git");
        createJob("Data Analyst", "Prepare reports and find trends in our sales data.", "Mumbai",
                JobStatus.CLOSED, "Python", "Excel", "MySQL");
    }

    private void seedCandidates() {
        if (candidateRepository.count() > 0) {
            return;
        }
        String[] firstNames = {"Priya", "Rahul", "Ananya", "Vikram", "Sneha", "Arjun"};
        String[] lastNames = {"Patel", "Singh", "Reddy", "Nair", "Gupta", "Joshi"};
        List<Skill> skills = skillRepository.findAll();
        String passwordHash = passwordEncoder.encode("Candidate@123");
        int number = 0;
        for (String lastName : lastNames) {
            for (String firstName : firstNames) {
                String email = firstName.toLowerCase() + "." + lastName.toLowerCase() + "@example.com";
                if (userRepository.existsByEmail(email)) {
                    continue;
                }
                Candidate candidate = new Candidate();
                candidate.setUser(createUser(firstName + " " + lastName, email, passwordHash, Role.CANDIDATE));
                candidate.setPhone("98765432" + (10 + number));
                candidate.setExperienceYears(number % 9);
                candidate.setResumeLink("https://example.com/resumes/" + firstName.toLowerCase() + "-" + lastName.toLowerCase());
                for (int i = 0; i < skills.size(); i++) {
                    if (i % 6 == number % 6) {
                        candidate.getSkills().add(skills.get(i));
                    }
                }
                candidateRepository.save(candidate);
                number++;
            }
        }
    }

    private void seedApplications() {
        List<Job> jobs = jobRepository.findAll();
        if (applicationRepository.count() > 0 || jobs.isEmpty()) {
            return;
        }
        User recruiter = userRepository.findByRoleOrderByName(Role.RECRUITER).get(0);
        Stage[] stages = Stage.values();
        int number = 0;
        for (Candidate candidate : candidateRepository.findAll()) {
            Job job = jobs.get(number % jobs.size());
            Stage stage = stages[number % stages.length];
            createApplication(candidate, job, stage, number % 10, recruiter);
            number++;
        }
    }

    private void seedUpdates() {
        if (candidateUpdateRepository.count() > 0) {
            return;
        }
        for (Application application : applicationRepository.findAll()) {
            String jobTitle = application.getJob().getTitle();
            String oldStatus = "";
            CandidateUpdate lastUpdate = null;
            for (StageHistory history : stageHistoryRepository.findByApplicationIdOrderByChangedAt(application.getId())) {
                String status = candidateUpdateService.getStatus(history.getToStage());
                if (status.equals(oldStatus)) {
                    continue;
                }
                CandidateUpdate update = new CandidateUpdate();
                update.setApplication(application);
                if (history.getFromStage() == null) {
                    update.setType(UpdateType.APPLIED);
                    update.setMessage("You applied for " + jobTitle + ". Your application is under review.");
                } else {
                    update.setType(UpdateType.STATUS_CHANGED);
                    update.setMessage("Your application for " + jobTitle + " has a new status: " + status);
                }
                update.setCreatedAt(history.getChangedAt());
                update.setSeenAt(history.getChangedAt().plus(1, ChronoUnit.HOURS));
                candidateUpdateRepository.save(update);
                oldStatus = status;
                lastUpdate = update;
            }
            if (lastUpdate != null && application.getId() % 2 == 1) {
                lastUpdate.setSeenAt(null);
                candidateUpdateRepository.save(lastUpdate);
            }
        }
    }

    private void seedInterviews() {
        if (interviewRepository.count() > 0) {
            return;
        }
        List<User> recruiters = userRepository.findByRoleOrderByName(Role.RECRUITER);
        ZoneId india = ZoneId.of("Asia/Kolkata");
        LocalDate today = LocalDate.now(india);
        int number = 0;
        for (Application application : applicationRepository.findAll()) {
            User recruiter = recruiters.get(number % recruiters.size());
            if (application.getCurrentStage() == Stage.INTERVIEW) {
                Instant start;
                if (number % 2 == 0) {
                    start = today.plusDays(1 + number / 2).atTime(10, 30).atZone(india).toInstant();
                } else {
                    start = today.minusDays(1).atTime(10 + number, 0).atZone(india).toInstant();
                }
                createInterview(application, recruiter, start);
                number++;
            }
            if (application.getCurrentStage() == Stage.OFFER) {
                Interview interview = createInterview(application, recruiter,
                        application.getStageEnteredAt().minus(1, ChronoUnit.DAYS));
                interview.setStatus(InterviewStatus.COMPLETED);
                interview.setRating(4);
                interview.setRecommendation(Recommendation.HIRE);
                interview.setComments("Good answers and clear communication.");
                interviewRepository.save(interview);
            }
        }
    }

    private Interview createInterview(Application application, User interviewer, Instant start) {
        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setRound("Technical round");
        interview.setScheduledAt(start);
        interview.setEndsAt(start.plus(45, ChronoUnit.MINUTES));
        interview.setMode(InterviewMode.ONLINE);
        interview.setMeetingPlace("https://meet.example.com/interview");
        interview.setInterviewer(interviewer);
        return interviewRepository.save(interview);
    }

    private void createApplication(Candidate candidate, Job job, Stage finalStage, int daysInStage, User recruiter) {
        List<Stage> path = new ArrayList<>();
        path.add(Stage.SOURCED);
        if (finalStage == Stage.REJECTED) {
            path.add(Stage.SCREENED);
            path.add(Stage.REJECTED);
        } else {
            for (Stage stage : Stage.values()) {
                if (stage != Stage.SOURCED && stage.ordinal() <= finalStage.ordinal()) {
                    path.add(stage);
                }
            }
        }

        Instant enteredAt = Instant.now().minus(daysInStage, ChronoUnit.DAYS).minus(1, ChronoUnit.HOURS);
        Instant time = enteredAt.minus(2L * (path.size() - 1), ChronoUnit.DAYS);

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setCurrentStage(finalStage);
        application.setStageEnteredAt(enteredAt);
        application.setCoverNote("I would like to work with your team as a " + job.getTitle() + ".");
        application.setCreatedAt(time);
        applicationRepository.save(application);

        Stage fromStage = null;
        for (Stage stage : path) {
            StageHistory history = new StageHistory();
            history.setApplication(application);
            history.setFromStage(fromStage);
            history.setToStage(stage);
            history.setChangedAt(time);
            if (fromStage == null) {
                history.setReason("Application submitted");
                history.setChangedBy(candidate.getUser());
            } else {
                history.setReason("Moved to next stage");
                history.setChangedBy(recruiter);
            }
            if (stage == Stage.REJECTED) {
                history.setReason("Not enough experience");
            }
            stageHistoryRepository.save(history);
            fromStage = stage;
            time = time.plus(2, ChronoUnit.DAYS);
        }
    }

    private void createJob(String title, String description, String location, JobStatus status, String... skillNames) {
        Job job = new Job();
        job.setTitle(title);
        job.setDescription(description);
        job.setLocation(location);
        job.setStatus(status);
        job.setCreatedBy(userRepository.findByRoleOrderByName(Role.ADMIN).get(0));
        for (String skillName : skillNames) {
            job.getSkills().add(skillRepository.findByName(skillName));
        }
        jobRepository.save(job);
    }

    private User createUser(String name, String email, String passwordHash, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(role);
        return userRepository.save(user);
    }
}
