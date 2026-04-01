package com.leetcode.repository;

import com.leetcode.entity.ContestParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContestParticipationRepository extends JpaRepository<ContestParticipation, Long> {
    List<ContestParticipation> findByContestId(Long contestId);
    Optional<ContestParticipation> findByContestIdAndParticipantName(Long contestId, String participantName);
}
