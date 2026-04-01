package com.leetcode.controller;

import com.leetcode.entity.*;
import com.leetcode.repository.*;
import com.leetcode.service.ContestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/contests")
public class ContestController {

    @Autowired
    private ContestRepository contestRepository;
    @Autowired
    private ContestQuestionRepository questionRepository;
    @Autowired
    private ContestParticipationRepository participationRepository;
    @Autowired
    private ContestAnswerRepository answerRepository;
    @Autowired
    private ContestService contestService;

    // ===== Contest CRUD =====

    @GetMapping
    public List<Contest> list() {
        return contestRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contest> get(@PathVariable Long id) {
        return contestRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Contest create(@RequestBody Contest contest) {
        if (contest.getStatus() == null) contest.setStatus("DRAFT");
        if (contest.getFullscreenRequired() == null) contest.setFullscreenRequired(false);
        if (contest.getTabSwitchDetection() == null) contest.setTabSwitchDetection(false);
        if (contest.getDurationMinutes() == null) contest.setDurationMinutes(120);
        return contestRepository.save(contest);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contest> update(@PathVariable Long id, @RequestBody Contest contest) {
        return contestRepository.findById(id).map(existing -> {
            existing.setTitle(contest.getTitle());
            existing.setDescription(contest.getDescription());
            existing.setStartTime(contest.getStartTime());
            existing.setEndTime(contest.getEndTime());
            existing.setDurationMinutes(contest.getDurationMinutes());
            existing.setFullscreenRequired(contest.getFullscreenRequired());
            existing.setTabSwitchDetection(contest.getTabSwitchDetection());
            existing.setStatus(contest.getStatus());
            return ResponseEntity.ok(contestRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contestRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // ===== Question CRUD =====

    @GetMapping("/{id}/questions")
    public List<ContestQuestion> getQuestions(@PathVariable Long id) {
        return questionRepository.findByContestIdOrderBySortOrder(id);
    }

    @PostMapping("/{id}/questions")
    public ContestQuestion addQuestion(@PathVariable Long id, @RequestBody ContestQuestion question) {
        question.setContestId(id);
        return questionRepository.save(question);
    }

    @PutMapping("/questions/{qid}")
    public ResponseEntity<ContestQuestion> updateQuestion(@PathVariable Long qid, @RequestBody ContestQuestion q) {
        return questionRepository.findById(qid).map(existing -> {
            existing.setType(q.getType());
            existing.setSortOrder(q.getSortOrder());
            existing.setPoints(q.getPoints());
            existing.setQuestionText(q.getQuestionText());
            existing.setOptions(q.getOptions());
            existing.setCorrectAnswer(q.getCorrectAnswer());
            existing.setProblemId(q.getProblemId());
            return ResponseEntity.ok(questionRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/questions/{qid}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long qid) {
        questionRepository.deleteById(qid);
        return ResponseEntity.ok().build();
    }

    // ===== Exam Flow =====

    @PostMapping("/{id}/start")
    public ResponseEntity<Map<String, Object>> startExam(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String name = body.get("participantName");
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(contestService.startExam(id, name));
    }

    @PostMapping("/participations/{pid}/answer")
    public ResponseEntity<Void> saveAnswer(@PathVariable Long pid, @RequestBody Map<String, Object> body) {
        Long questionId = Long.valueOf(body.get("questionId").toString());
        String answerContent = body.get("answerContent") != null ? body.get("answerContent").toString() : null;
        Long submissionId = body.get("submissionId") != null ? Long.valueOf(body.get("submissionId").toString()) : null;
        contestService.saveAnswer(pid, questionId, answerContent, submissionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/participations/{pid}/submit")
    public ResponseEntity<Map<String, Object>> submitExam(@PathVariable Long pid) {
        return ResponseEntity.ok(contestService.submitExam(pid));
    }

    // ===== Results =====

    @GetMapping("/{id}/results")
    public Map<String, Object> getResults(@PathVariable Long id) {
        Contest contest = contestRepository.findById(id).orElseThrow();
        List<ContestParticipation> participations = participationRepository.findByContestId(id);
        List<ContestQuestion> questions = questionRepository.findByContestIdOrderBySortOrder(id);

        List<Map<String, Object>> rows = new ArrayList<>();
        for (ContestParticipation p : participations) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("participationId", p.getId());
            row.put("participantName", p.getParticipantName());
            row.put("totalScore", p.getTotalScore());
            row.put("status", p.getStatus());
            row.put("submittedAt", p.getSubmittedAt());
            row.put("answers", answerRepository.findByParticipationId(p.getId()));
            rows.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("contest", contest);
        result.put("questions", questions);
        result.put("participants", rows);
        return result;
    }

    @GetMapping("/participations/{pid}")
    public Map<String, Object> getParticipation(@PathVariable Long pid) {
        ContestParticipation p = participationRepository.findById(pid).orElseThrow();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("participation", p);
        result.put("answers", answerRepository.findByParticipationId(pid));
        return result;
    }
}
