package com.leetcode.repository;

import com.leetcode.entity.ContestQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContestQuestionRepository extends JpaRepository<ContestQuestion, Long> {
    List<ContestQuestion> findByContestIdOrderBySortOrder(Long contestId);
    void deleteByContestId(Long contestId);
}
