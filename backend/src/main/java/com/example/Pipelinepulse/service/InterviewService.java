package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.FeedbackRequest;
import com.example.Pipelinepulse.dto.InterviewRequest;
import com.example.Pipelinepulse.dto.InterviewResponse;
import com.example.Pipelinepulse.entity.*;
import com.example.Pipelinepulse.repository.ApplicationRepository;
import com.example.Pipelinepulse.repository.InterviewRepository;
import com.example.Pipelinepulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewService {

    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm").withZone(INDIA);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM").withZone(INDIA);

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final StageService stageService;
    private final CandidateUpdateService candidateUpdateService;

    public InterviewResponse schedule(Long applicationId, InterviewRequest request, User user) {
        Application application = applicationRepository.findById(applicationId).orElse(null);
        if (application == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found");
        }
        checkNotClosed(application);

        Interview interview = new Interview();
        interview.setApplication(application);
        copyFields(request, interview);
        checkClash(interview, 0L);
        interviewRepository.save(interview);

        Stage stage = application.getCurrentStage();
        if (stage == Stage.SOURCED || stage == Stage.SCREENED || stage == Stage.SUBMITTED) {
            stageService.changeStage(application, Stage.INTERVIEW, "Interview scheduled", user);
        }
        candidateUpdateService.save(application, UpdateType.INTERVIEW_SCHEDULED,
                "Your interview for " + application.getJob().getTitle() + " is on " + describe(interview));
        return InterviewResponse.from(interview);
    }

    public InterviewResponse update(Long id, InterviewRequest request) {
        Interview interview = findInterview(id);
        checkScheduled(interview);
        checkNotClosed(interview.getApplication());

        Instant oldStart = interview.getScheduledAt();
        Instant oldEnd = interview.getEndsAt();
        InterviewMode oldMode = interview.getMode();
        String oldPlace = interview.getMeetingPlace();

        copyFields(request, interview);
        checkClash(interview, id);
        interviewRepository.save(interview);

        String jobTitle = interview.getApplication().getJob().getTitle();
        if (!oldStart.equals(interview.getScheduledAt()) || !oldEnd.equals(interview.getEndsAt())) {
            candidateUpdateService.save(interview.getApplication(), UpdateType.INTERVIEW_MOVED,
                    "Your interview for " + jobTitle + " has moved to " + describe(interview));
        } else if (oldMode != interview.getMode() || !Objects.equals(oldPlace, interview.getMeetingPlace())) {
            candidateUpdateService.save(interview.getApplication(), UpdateType.INTERVIEW_MOVED,
                    "The details of your interview for " + jobTitle + " have changed. It is on " + describe(interview));
        }
        return InterviewResponse.from(interview);
    }

    public InterviewResponse cancel(Long id) {
        Interview interview = findInterview(id);
        checkScheduled(interview);
        interview.setStatus(InterviewStatus.CANCELLED);
        interviewRepository.save(interview);
        candidateUpdateService.save(interview.getApplication(), UpdateType.INTERVIEW_CANCELLED,
                "Your interview for " + interview.getApplication().getJob().getTitle() + " on "
                        + DAY.format(interview.getScheduledAt()) + " was cancelled");
        return InterviewResponse.from(interview);
    }

    public void cancelUpcoming(Long applicationId) {
        for (Interview interview : interviewRepository.findByApplicationIdOrderByScheduledAtDesc(applicationId)) {
            if (interview.getStatus() == InterviewStatus.SCHEDULED && interview.getEndsAt().isAfter(Instant.now())) {
                cancel(interview.getId());
            }
        }
    }

    public InterviewResponse saveFeedback(Long id, FeedbackRequest request) {
        Interview interview = findInterview(id);
        checkScheduled(interview);
        interview.setRating(request.getRating());
        interview.setRecommendation(request.getRecommendation());
        interview.setComments(request.getComments());
        interview.setStatus(InterviewStatus.COMPLETED);
        return InterviewResponse.from(interviewRepository.save(interview));
    }

    public List<InterviewResponse> getByApplication(Long applicationId) {
        return toResponses(interviewRepository.findByApplicationIdOrderByScheduledAtDesc(applicationId));
    }

    public List<InterviewResponse> getUpcoming() {
        return toResponses(interviewRepository.findByStatusAndEndsAtAfterOrderByScheduledAt(
                InterviewStatus.SCHEDULED, Instant.now()));
    }

    public List<InterviewResponse> getFeedbackPending() {
        return toResponses(interviewRepository.findByStatusAndEndsAtLessThanEqualOrderByEndsAt(
                InterviewStatus.SCHEDULED, Instant.now()));
    }

    private void copyFields(InterviewRequest request, Interview interview) {
        int minutes = request.getMinutes();
        if (minutes != 30 && minutes != 45 && minutes != 60 && minutes != 90) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Length must be 30, 45, 60 or 90 minutes");
        }
        if (!request.getStartsAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time must be in the future");
        }

        String meetingPlace = request.getMeetingPlace();
        if (meetingPlace != null) {
            meetingPlace = meetingPlace.trim();
            if (meetingPlace.isEmpty()) {
                meetingPlace = null;
            }
        }
        if (request.getMode() == InterviewMode.ONLINE && meetingPlace != null
                && !meetingPlace.startsWith("http://") && !meetingPlace.startsWith("https://")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meeting link must start with http:// or https://");
        }

        User interviewer = userRepository.findById(request.getInterviewerId()).orElse(null);
        if (interviewer == null || !interviewer.isActive() || interviewer.getRole() == Role.CANDIDATE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick an active staff member as interviewer");
        }

        interview.setRound(request.getRound().trim());
        interview.setScheduledAt(request.getStartsAt());
        interview.setEndsAt(request.getStartsAt().plus(minutes, ChronoUnit.MINUTES));
        interview.setMode(request.getMode());
        interview.setMeetingPlace(meetingPlace);
        interview.setInterviewer(interviewer);
    }

    private void checkClash(Interview interview, Long ownId) {
        Instant start = interview.getScheduledAt();
        Instant end = interview.getEndsAt();
        Interview clash = interviewRepository
                .findFirstByInterviewerIdAndStatusAndScheduledAtLessThanAndEndsAtGreaterThanAndIdNot(
                        interview.getInterviewer().getId(), InterviewStatus.SCHEDULED, end, start, ownId)
                .orElse(null);
        if (clash != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    interview.getInterviewer().getName() + " already has an interview " + describeTime(clash));
        }

        clash = interviewRepository
                .findFirstByApplicationCandidateIdAndStatusAndScheduledAtLessThanAndEndsAtGreaterThanAndIdNot(
                        interview.getApplication().getCandidate().getId(), InterviewStatus.SCHEDULED, end, start, ownId)
                .orElse(null);
        if (clash != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This candidate already has an interview " + describeTime(clash));
        }
    }

    private void checkNotClosed(Application application) {
        if (application.getCurrentStage() == Stage.PLACED || application.getCurrentStage() == Stage.REJECTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This application is closed");
        }
    }

    private void checkScheduled(Interview interview) {
        if (interview.getStatus() != InterviewStatus.SCHEDULED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This interview is already completed or cancelled");
        }
    }

    private String describeTime(Interview interview) {
        return "from " + TIME.format(interview.getScheduledAt()) + " to " + TIME.format(interview.getEndsAt())
                + " on " + DAY.format(interview.getScheduledAt()) + " (India time)";
    }

    private String describe(Interview interview) {
        String mode = "in person";
        if (interview.getMode() == InterviewMode.ONLINE) {
            mode = "online";
        }
        return DAY.format(interview.getScheduledAt()) + " at " + TIME.format(interview.getScheduledAt())
                + " (India time), " + mode;
    }

    private Interview findInterview(Long id) {
        Interview interview = interviewRepository.findById(id).orElse(null);
        if (interview == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview not found");
        }
        return interview;
    }

    private List<InterviewResponse> toResponses(List<Interview> interviews) {
        List<InterviewResponse> result = new ArrayList<>();
        for (Interview interview : interviews) {
            result.add(InterviewResponse.from(interview));
        }
        return result;
    }
}
