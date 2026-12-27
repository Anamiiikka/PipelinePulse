package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.CandidateUpdateResponse;
import com.example.Pipelinepulse.entity.Application;
import com.example.Pipelinepulse.entity.CandidateUpdate;
import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.UpdateType;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.CandidateUpdateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidateUpdateService {

    private final CandidateUpdateRepository candidateUpdateRepository;

    public String getStatus(Stage stage) {
        if (stage == Stage.INTERVIEW) {
            return "Interview";
        }
        if (stage == Stage.OFFER) {
            return "Offer";
        }
        if (stage == Stage.PLACED) {
            return "Hired";
        }
        if (stage == Stage.REJECTED) {
            return "Not selected";
        }
        return "Under review";
    }

    public void saveApplied(Application application) {
        save(application, UpdateType.APPLIED,
                "You applied for " + application.getJob().getTitle() + ". Your application is under review.");
    }

    public void saveStatusChange(Application application, Stage oldStage) {
        String oldStatus = getStatus(oldStage);
        String newStatus = getStatus(application.getCurrentStage());
        if (oldStatus.equals(newStatus)) {
            return;
        }
        save(application, UpdateType.STATUS_CHANGED,
                "Your application for " + application.getJob().getTitle() + " has a new status: " + newStatus);
    }

    public void save(Application application, UpdateType type, String message) {
        CandidateUpdate update = new CandidateUpdate();
        update.setApplication(application);
        update.setType(type);
        update.setMessage(message);
        update.setCreatedAt(Instant.now());
        candidateUpdateRepository.save(update);
    }

    public List<CandidateUpdateResponse> getMine(User user) {
        return toResponses(candidateUpdateRepository.findByApplicationCandidateUserIdOrderByCreatedAtDesc(user.getId()));
    }

    public List<CandidateUpdateResponse> getByApplication(Long applicationId) {
        return toResponses(candidateUpdateRepository.findByApplicationIdOrderByCreatedAtDesc(applicationId));
    }

    public long getUnreadCount(User user) {
        return candidateUpdateRepository.countByApplicationCandidateUserIdAndSeenAtIsNull(user.getId());
    }

    public void markAllSeen(User user) {
        Instant now = Instant.now();
        for (CandidateUpdate update : candidateUpdateRepository.findByApplicationCandidateUserIdAndSeenAtIsNull(user.getId())) {
            update.setSeenAt(now);
            candidateUpdateRepository.save(update);
        }
    }

    private List<CandidateUpdateResponse> toResponses(List<CandidateUpdate> updates) {
        List<CandidateUpdateResponse> result = new ArrayList<>();
        for (CandidateUpdate update : updates) {
            result.add(CandidateUpdateResponse.from(update));
        }
        return result;
    }
}
