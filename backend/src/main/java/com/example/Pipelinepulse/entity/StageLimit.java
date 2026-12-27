package com.example.Pipelinepulse.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "stage_limits")
@Getter
@Setter
public class StageLimit {

    @Id
    @Enumerated(EnumType.STRING)
    private Stage stage;

    private int maxDays;
}
