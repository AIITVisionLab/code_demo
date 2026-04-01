package com.leetcode.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ContestQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long contestId;
    private String type; // SINGLE_CHOICE, FILL_BLANK, PROGRAMMING
    private Integer sortOrder;
    private Integer points;
    @Column(columnDefinition = "TEXT")
    private String questionText;
    @Column(columnDefinition = "TEXT")
    private String options; // JSON array for choice options
    private String correctAnswer;
    private Long problemId; // FK to Problem for PROGRAMMING type
}
