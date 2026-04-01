package com.leetcode.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ContestAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long participationId;
    private Long questionId;
    @Column(columnDefinition = "TEXT")
    private String answerContent;
    private Long submissionId;
    private Integer earnedPoints;
    private Boolean correct;
}
