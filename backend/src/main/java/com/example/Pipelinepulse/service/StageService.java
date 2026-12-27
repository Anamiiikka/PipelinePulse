package com.example.Pipelinepulse.service;

import com.example.Pipelinepulse.entity.Application;
import com.example.Pipelinepulse.entity.Stage;
import com.example.Pipelinepulse.entity.StageHistory;
import com.example.Pipelinepulse.entity.User;
import com.example.Pipelinepulse.repository.ApplicationRepository;
import com.example.Pipelinepulse.repository.StageHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class StageService {

    private final ApplicationRepository applicationRepository;
    private final StageHistoryRepository stageHistoryRepository;

    public void changeStage(Application application, Stage newStage, String reason, User user) {
        Instant now = Instant.now();

        StageHistory history = new StageHistory();
        history.setApplication(application);
        history.setFromStage(application.getCurrentStage());
        history.setToStage(newStage);
        history.setReason(reason);
        history.setChangedAt(now);
        history.setChangedBy(user);

        application.setCurrentStage(newStage);
        application.setStageEnteredAt(now);
        applicationRepository.save(application);
        stageHistoryRepository.save(history);
    }
}
