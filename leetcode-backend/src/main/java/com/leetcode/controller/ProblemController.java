package com.leetcode.controller;

import com.leetcode.entity.Problem;
import com.leetcode.repository.ProblemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    @Autowired
    private ProblemRepository problemRepository;

    @GetMapping
    public List<Problem> getAllProblems() {
        return problemRepository.findAll();
    }

    @GetMapping("/{id}")
    public Problem getProblem(@PathVariable Long id) {
        return problemRepository.findById(id).orElse(null);
    }

    @PostMapping
    public Problem createProblem(@RequestBody Problem problem) {
        applyDefaults(problem);
        return problemRepository.save(problem);
    }

    @PutMapping("/{id}")
    public Problem updateProblem(@PathVariable Long id, @RequestBody Problem problemDetails) {
        Problem problem = problemRepository.findById(id).orElseThrow();
        problem.setTitle(problemDetails.getTitle());
        problem.setDescription(problemDetails.getDescription());
        problem.setDifficulty(problemDetails.getDifficulty());
        problem.setTags(problemDetails.getTags());
        problem.setConstraintsText(problemDetails.getConstraintsText());
        problem.setTemplateCode(problemDetails.getTemplateCode());
        problem.setLanguageTemplates(problemDetails.getLanguageTemplates());
        problem.setExamples(problemDetails.getExamples());
        problem.setHiddenTestCases(problemDetails.getHiddenTestCases());
        problem.setTimeLimitMs(problemDetails.getTimeLimitMs());
        problem.setMemoryLimitKb(problemDetails.getMemoryLimitKb());
        applyDefaults(problem);
        return problemRepository.save(problem);
    }

    @DeleteMapping("/{id}")
    public void deleteProblem(@PathVariable Long id) {
        problemRepository.deleteById(id);
    }

    private void applyDefaults(Problem problem) {
        if (problem.getTimeLimitMs() == null) {
            problem.setTimeLimitMs(1000);
        }
        if (problem.getMemoryLimitKb() == null) {
            problem.setMemoryLimitKb(262144);
        }
        if (problem.getExamples() == null) {
            problem.setExamples("[]");
        }
        if (problem.getHiddenTestCases() == null) {
            problem.setHiddenTestCases("[]");
        }
        if (problem.getLanguageTemplates() == null) {
            problem.setLanguageTemplates("{}");
        }

        problem.setTemplateCode(normalizeTemplate(problem.getTemplateCode()));
        problem.setLanguageTemplates(normalizeTemplate(problem.getLanguageTemplates()));
    }

    private String normalizeTemplate(String value) {
        if (value == null) {
            return null;
        }
        return value
                .replace("\\r\\n", "\n")
                .replace("\\n", "\n")
                .replace("\r\n", "\n");
    }
}
