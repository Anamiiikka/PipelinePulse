package com.example.Pipelinepulse.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CandidatePageResponse {

    private List<CandidateResponse> candidates;
    private long total;
}
