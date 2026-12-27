package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.dto.AttentionResponse;
import com.example.Pipelinepulse.entity.Application;
import com.example.Pipelinepulse.entity.StageLimit;
import com.example.Pipelinepulse.repository.ApplicationRepository;
import com.example.Pipelinepulse.repository.StageLimitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AttentionService {

    private final StageLimitRepository stageLimitRepository;
    private final ApplicationRepository applicationRepository;

    public List<AttentionResponse> getAll() {
        Instant now = Instant.now();
        List<AttentionResponse> result = new ArrayList<>();
        for (StageLimit limit : stageLimitRepository.findAll()) {
            Instant oldest = now.minus(limit.getMaxDays(), ChronoUnit.DAYS);
            List<Application> applications =
                    applicationRepository.findByCurrentStageAndStageEnteredAtBefore(limit.getStage(), oldest);
            for (Application application : applications) {
                Instant dueAt = application.getStageEnteredAt().plus(limit.getMaxDays(), ChronoUnit.DAYS);
                long daysOver = ChronoUnit.DAYS.between(dueAt, now);
                result.add(new AttentionResponse(application.getId(),
                        application.getCandidate().getUser().getName(), application.getJob().getTitle(),
                        application.getCurrentStage(), limit.getMaxDays(), dueAt, daysOver));
            }
        }
        result.sort((a, b) -> a.getDueAt().compareTo(b.getDueAt()));
        return result;
    }
}
