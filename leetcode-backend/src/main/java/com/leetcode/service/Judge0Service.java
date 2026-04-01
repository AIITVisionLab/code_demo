package com.leetcode.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;
import java.util.HashMap;

@Service
public class Judge0Service {

    @Value("${judge0.url}")
    private String judge0Url;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> submitCode(String sourceCode, Integer languageId, String expectedOutput, String stdin) {
        String url = judge0Url + "/submissions?base64_encoded=false&wait=true";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> body = new HashMap<>();
        body.put("source_code", sourceCode);
        body.put("language_id", languageId);
        if (stdin != null && !stdin.isEmpty()) {
            body.put("stdin", stdin);
        }
        if (expectedOutput != null && !expectedOutput.isEmpty()) {
            body.put("expected_output", expectedOutput);
        }

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            return response.getBody();
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return error;
        }
    }
}
