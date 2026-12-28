package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.*;
import com.example.Pipelinepulse.entity.*;
import com.example.Pipelinepulse.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StageHistoryRepository stageHistoryRepository;
    private final ActivityRepository activityRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final InterviewRepository interviewRepository;
    private final StageService stageService;
    private final InterviewService interviewService;
    private final CandidateUpdateService candidateUpdateService;

    public MyApplicationResponse apply(User user, ApplyRequest request) {
        Candidate candidate = findCandidate(user);
        Job job = jobRepository.findById(request.getJobId()).orElse(null);
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This job is closed");
        }
        if (applicationRepository.existsByCandidateIdAndJobId(candidate.getId(), job.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already applied to this job");
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        if (request.getCoverNote() != null && !request.getCoverNote().isBlank()) {
            application.setCoverNote(request.getCoverNote().trim());
        }
        application.setCreatedAt(Instant.now());
        stageService.changeStage(application, Stage.SOURCED, "Application submitted", user);
        candidateUpdateService.saveApplied(application);
        return toMyApplication(application);
    }

    public List<MyApplicationResponse> getMine(User user) {
        Candidate candidate = findCandidate(user);
        List<MyApplicationResponse> result = new ArrayList<>();
        for (Application application : applicationRepository.findByCandidateIdOrderByCreatedAtDesc(candidate.getId())) {
            result.add(toMyApplication(application));
        }
        return result;
    }

    public List<ApplicationResponse> getAll(Long jobId, Stage stage) {
        List<ApplicationResponse> result = new ArrayList<>();
        for (Application application : applicationRepository.search(jobId, stage)) {
            result.add(ApplicationResponse.from(application));
        }
        return result;
    }

    public List<ApplicationResponse> getByCandidate(Long candidateId) {
        List<ApplicationResponse> result = new ArrayList<>();
        for (Application application : applicationRepository.findByCandidateIdOrderByCreatedAtDesc(candidateId)) {
            result.add(ApplicationResponse.from(application));
        }
        return result;
    }

    public ApplicationDetailResponse getOne(Long id) {
        return ApplicationDetailResponse.from(findApplication(id));
    }

    public ApplicationDetailResponse moveToNextStage(Long id, User user) {
        Application application = findApplication(id);
        Stage oldStage = application.getCurrentStage();
        Stage nextStage = getNextStage(oldStage);
        if (nextStage == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This application is closed");
        }
        stageService.changeStage(application, nextStage, "Moved to next stage", user);
        cancelInterviewsIfClosed(application);
        candidateUpdateService.saveStatusChange(application, oldStage);
        return ApplicationDetailResponse.from(application);
    }

    public ApplicationDetailResponse changeStage(Long id, StageRequest request, User user) {
        Application application = findApplication(id);
        Stage oldStage = application.getCurrentStage();
        if (oldStage == request.getStage()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The application is already at this stage");
        }
        String reason = request.getReason();
        if (reason == null || reason.isBlank()) {
            reason = "Manual update";
        }
        stageService.changeStage(application, request.getStage(), reason, user);
        cancelInterviewsIfClosed(application);
        candidateUpdateService.saveStatusChange(application, oldStage);
        return ApplicationDetailResponse.from(application);
    }

    public List<StageHistoryResponse> getHistory(Long id) {
        findApplication(id);
        List<StageHistoryResponse> result = new ArrayList<>();
        for (StageHistory history : stageHistoryRepository.findByApplicationIdOrderByChangedAtDesc(id)) {
            result.add(StageHistoryResponse.from(history));
        }
        return result;
    }

    public List<ActivityResponse> getActivities(Long id) {
        findApplication(id);
        List<ActivityResponse> result = new ArrayList<>();
        for (Activity activity : activityRepository.findByApplicationIdOrderByCreatedAtDesc(id)) {
            result.add(ActivityResponse.from(activity));
        }
        return result;
    }

    public ActivityResponse addActivity(Long id, ActivityRequest request, User user) {
        Activity activity = new Activity();
        activity.setApplication(findApplication(id));
        activity.setType(request.getType());
        activity.setText(request.getText().trim());
        activity.setCreatedBy(user);
        activity.setCreatedAt(Instant.now());
        return ActivityResponse.from(activityRepository.save(activity));
    }

    public List<CandidateUpdateResponse> getUpdates(Long id) {
        findApplication(id);
        return candidateUpdateService.getByApplication(id);
    }

    private MyApplicationResponse toMyApplication(Application application) {
        Stage stage = application.getCurrentStage();
        MyInterviewResponse nextInterview = null;
        if (stage != Stage.PLACED && stage != Stage.REJECTED) {
            Interview interview = interviewRepository
                    .findFirstByApplicationIdAndStatusAndEndsAtAfterOrderByScheduledAt(
                            application.getId(), InterviewStatus.SCHEDULED, Instant.now())
                    .orElse(null);
            if (interview != null) {
                nextInterview = MyInterviewResponse.from(interview);
            }
        }
        return MyApplicationResponse.from(application, candidateUpdateService.getStatus(stage), nextInterview);
    }

    private void cancelInterviewsIfClosed(Application application) {
        Stage stage = application.getCurrentStage();
        if (stage == Stage.PLACED || stage == Stage.REJECTED) {
            interviewService.cancelUpcoming(application.getId());
        }
    }

    private Stage getNextStage(Stage stage) {
        if (stage == Stage.SOURCED) {
            return Stage.SCREENED;
        }
        if (stage == Stage.SCREENED) {
            return Stage.SUBMITTED;
        }
        if (stage == Stage.SUBMITTED) {
            return Stage.INTERVIEW;
        }
        if (stage == Stage.INTERVIEW) {
            return Stage.OFFER;
        }
        if (stage == Stage.OFFER) {
            return Stage.PLACED;
        }
        return null;
    }

    private Application findApplication(Long id) {
        Application application = applicationRepository.findById(id).orElse(null);
        if (application == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found");
        }
        return application;
    }

    private Candidate findCandidate(User user) {
        Candidate candidate = candidateRepository.findByUserId(user.getId()).orElse(null);
        if (candidate == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found");
        }
        return candidate;
    }
}
