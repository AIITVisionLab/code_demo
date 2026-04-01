package com.leetcode.repository;

import com.leetcode.entity.ContestAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContestAnswerRepository extends JpaRepository<ContestAnswer, Long> {
    List<ContestAnswer> findByParticipationId(Long participationId);
    Optional<ContestAnswer> findByParticipationIdAndQuestionId(Long participationId, Long questionId);
}
