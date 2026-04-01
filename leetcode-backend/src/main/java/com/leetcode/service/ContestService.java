package com.leetcode.service;

import com.leetcode.entity.*;
import com.leetcode.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ContestService {

    @Autowired
    private ContestRepository contestRepository;
    @Autowired
    private ContestQuestionRepository questionRepository;
    @Autowired
    private ContestParticipationRepository participationRepository;
    @Autowired
    private ContestAnswerRepository answerRepository;
    @Autowired
    private SubmissionRepository submissionRepository;

    public Map<String, Object> startExam(Long contestId, String participantName) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new RuntimeException("竞赛不存在"));

        // Check if already participating
        Optional<ContestParticipation> existing =
                participationRepository.findByContestIdAndParticipantName(contestId, participantName);
        if (existing.isPresent()) {
            ContestParticipation p = existing.get();
            if ("SUBMITTED".equals(p.getStatus())) {
                throw new RuntimeException("您已提交过此考试");
            }
            return buildExamData(p);
        }

        ContestParticipation participation = new ContestParticipation();
        participation.setContestId(contestId);
        participation.setParticipantName(participantName);
        participation.setStartedAt(LocalDateTime.now());
        participation.setStatus("IN_PROGRESS");
        participation.setTotalScore(0);
        participationRepository.save(participation);

        return buildExamData(participation);
    }

    private Map<String, Object> buildExamData(ContestParticipation participation) {
        Contest contest = contestRepository.findById(participation.getContestId()).orElseThrow();
        List<ContestQuestion> questions = questionRepository
                .findByContestIdOrderBySortOrder(participation.getContestId());

        // Strip correct answers for exam view
        List<Map<String, Object>> questionList = new ArrayList<>();
        for (ContestQuestion q : questions) {
            Map<String, Object> qMap = new LinkedHashMap<>();
            qMap.put("id", q.getId());
            qMap.put("type", q.getType());
            qMap.put("sortOrder", q.getSortOrder());
            qMap.put("points", q.getPoints());
            qMap.put("questionText", q.getQuestionText());
            qMap.put("options", q.getOptions());
            qMap.put("problemId", q.getProblemId());
            questionList.add(qMap);
        }

        // Load existing answers
        List<ContestAnswer> answers = answerRepository.findByParticipationId(participation.getId());
        Map<Long, String> answerMap = new HashMap<>();
        Map<Long, Long> submissionMap = new HashMap<>();
        for (ContestAnswer a : answers) {
            answerMap.put(a.getQuestionId(), a.getAnswerContent());
            submissionMap.put(a.getQuestionId(), a.getSubmissionId());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("participationId", participation.getId());
        result.put("contestTitle", contest.getTitle());
        result.put("durationMinutes", contest.getDurationMinutes());
        result.put("startedAt", participation.getStartedAt());
        result.put("fullscreenRequired", contest.getFullscreenRequired());
        result.put("tabSwitchDetection", contest.getTabSwitchDetection());
        result.put("questions", questionList);
        result.put("answers", answerMap);
        result.put("submissions", submissionMap);
        return result;
    }

    public void saveAnswer(Long participationId, Long questionId, String answerContent, Long submissionId) {
        Optional<ContestAnswer> existing = answerRepository
                .findByParticipationIdAndQuestionId(participationId, questionId);
        ContestAnswer answer = existing.orElseGet(ContestAnswer::new);
        answer.setParticipationId(participationId);
        answer.setQuestionId(questionId);
        if (answerContent != null) answer.setAnswerContent(answerContent);
        if (submissionId != null) answer.setSubmissionId(submissionId);
        answerRepository.save(answer);
    }

    @Transactional
    public Map<String, Object> submitExam(Long participationId) {
        ContestParticipation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new RuntimeException("参与记录不存在"));
        if ("SUBMITTED".equals(participation.getStatus())) {
            throw new RuntimeException("已提交过");
        }

        List<ContestAnswer> answers = answerRepository.findByParticipationId(participationId);
        List<ContestQuestion> questions = questionRepository
                .findByContestIdOrderBySortOrder(participation.getContestId());
        Map<Long, ContestQuestion> questionMap = new HashMap<>();
        for (ContestQuestion q : questions) questionMap.put(q.getId(), q);

        int totalScore = 0;
        for (ContestAnswer answer : answers) {
            ContestQuestion question = questionMap.get(answer.getQuestionId());
            if (question == null) continue;

            boolean correct = false;
            if ("PROGRAMMING".equals(question.getType())) {
                if (answer.getSubmissionId() != null) {
                    Optional<Submission> sub = submissionRepository.findById(answer.getSubmissionId());
                    correct = sub.isPresent() && "Accepted".equals(sub.get().getStatus());
                }
            } else {
                String expected = question.getCorrectAnswer();
                String actual = answer.getAnswerContent();
                if (expected != null && actual != null) {
                    correct = expected.trim().equalsIgnoreCase(actual.trim());
                }
            }

            int earned = correct ? question.getPoints() : 0;
            answer.setCorrect(correct);
            answer.setEarnedPoints(earned);
            answerRepository.save(answer);
            totalScore += earned;
        }

        participation.setTotalScore(totalScore);
        participation.setSubmittedAt(LocalDateTime.now());
        participation.setStatus("SUBMITTED");
        participationRepository.save(participation);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalScore", totalScore);
        result.put("status", "SUBMITTED");
        return result;
    }
}
