package com.leetcode.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long problemId;
    @Column(columnDefinition = "TEXT")
    private String sourceCode;
    private Integer languageId; // Judge0 language id
    private String status; // Pending, Accepted, Wrong Answer, Compilation Error, etc.
    @Column(columnDefinition = "TEXT")
    private String output; // Output or error message
    private LocalDateTime submitTime;
}
