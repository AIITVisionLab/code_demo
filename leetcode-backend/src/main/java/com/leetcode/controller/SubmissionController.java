package com.leetcode.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leetcode.entity.Problem;
import com.leetcode.entity.Submission;
import com.leetcode.repository.ProblemRepository;
import com.leetcode.repository.SubmissionRepository;
import com.leetcode.service.Judge0Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private Judge0Service judge0Service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping
    public Submission submitCode(@RequestBody Submission submissionRequest) {
        Problem problem = problemRepository.findById(submissionRequest.getProblemId()).orElseThrow();
        List<Map<String, String>> hiddenCases = parseTestCases(problem.getHiddenTestCases());
        List<Map<String, String>> exampleCases = parseTestCases(problem.getExamples());
        List<Map<String, String>> effectiveCases = hiddenCases.isEmpty() ? exampleCases : hiddenCases;

        Submission submission = new Submission();
        submission.setProblemId(submissionRequest.getProblemId());
        submission.setSourceCode(submissionRequest.getSourceCode());
        submission.setLanguageId(submissionRequest.getLanguageId());
        submission.setSubmitTime(LocalDateTime.now());

        if (effectiveCases.isEmpty()) {
            Map<String, Object> singleResult = judge0Service.submitCode(
                submissionRequest.getSourceCode(),
                submissionRequest.getLanguageId(),
                null,
                ""
            );
            submission.setStatus(extractStatus(singleResult));
            submission.setOutput(extractOutput(singleResult));
            return submissionRepository.save(submission);
        }

        for (int index = 0; index < effectiveCases.size(); index++) {
            Map<String, String> testCase = effectiveCases.get(index);
            Map<String, Object> result = judge0Service.submitCode(
                submissionRequest.getSourceCode(),
                submissionRequest.getLanguageId(),
                safeValue(testCase.get("output")),
                safeValue(testCase.get("input"))
            );

            String status = extractStatus(result);
            if (!"Accepted".equalsIgnoreCase(status)) {
                submission.setStatus(status);
                submission.setOutput("第 " + (index + 1) + " 个测试点未通过\n" + extractOutput(result));
                return submissionRepository.save(submission);
            }
        }

        submission.setStatus("Accepted");
        submission.setOutput("通过 " + effectiveCases.size() + "/" + effectiveCases.size() + " 个测试点");
        return submissionRepository.save(submission);
    }

    @PostMapping("/run")
    public Map<String, Object> runCode(@RequestBody Map<String, Object> payload) {
        Object sourceCodeObject = payload.get("sourceCode");
        Object languageIdObject = payload.get("languageId");
        Object stdinObject = payload.get("stdin");

        String sourceCode = sourceCodeObject == null ? "" : String.valueOf(sourceCodeObject);
        Integer languageId = languageIdObject instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(languageIdObject));
        String stdin = stdinObject == null ? "" : String.valueOf(stdinObject);

        Map<String, Object> result = judge0Service.submitCode(sourceCode, languageId, null, stdin);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", extractStatus(result));
        response.put("output", extractOutput(result));
        return response;
    }

    @GetMapping("/problem/{problemId}")
    public List<Submission> getSubmissionsForProblem(@PathVariable Long problemId) {
        return submissionRepository.findAll().stream().filter(item -> item.getProblemId().equals(problemId)).toList();
    }

    private List<Map<String, String>> parseTestCases(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(rawJson, new TypeReference<List<Map<String, String>>>() { });
        } catch (Exception exception) {
            return Collections.emptyList();
        }
    }

    private String extractStatus(Map<String, Object> result) {
        if (result == null) {
            return "Error";
        }
        Object error = result.get("error");
        if (error instanceof String errorMessage && !errorMessage.isBlank()) {
            return "Judge Error";
        }
        Object statusObject = result.get("status");
        if (statusObject instanceof Map<?, ?> statusMap) {
            Object description = statusMap.get("description");
            if (description instanceof String descriptionText && !descriptionText.isBlank()) {
                return descriptionText;
            }
        }
        return "Error";
    }

    private String extractOutput(Map<String, Object> result) {
        if (result == null) {
            return "Judge0 未返回结果";
        }
        if (result.get("compile_output") instanceof String compileOutput && !compileOutput.isBlank()) {
            return compileOutput;
        }
        if (result.get("stderr") instanceof String stderr && !stderr.isBlank()) {
            return stderr;
        }
        if (result.get("stdout") instanceof String stdout && !stdout.isBlank()) {
            return stdout;
        }
        if (result.get("message") instanceof String message && !message.isBlank()) {
            return message;
        }
        if (result.get("error") instanceof String error && !error.isBlank()) {
            return error;
        }
        return "无输出";
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
    }
}
