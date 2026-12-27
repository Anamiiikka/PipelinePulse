package com.example.Pipelinepulse.dto;

import com.example.Pipelinepulse.entity.Stage;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StageCountResponse {

    private Stage stage;
    private long count;
}
