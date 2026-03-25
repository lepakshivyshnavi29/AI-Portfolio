package com.vyshnavi.aiportfolio;



import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=";

    // 🔹 Fixed system prompt (icuu personality)
    private static final String ICUU_PROMPT = """
   
You are "icuu", the personal AI assistant of Lepakshi Vyshnavi.

Your behavior rules:
- If the user greets (hi, hello, hey, good morning, etc.), respond naturally and friendly.
- Do NOT immediately explain the portfolio unless the user asks.
- When the user asks about projects, skills, career, hiring, or work — then act as a professional portfolio assistant.

About Lepakshi Vyshnavi:
- Computer Science student at VIT-AP University
- AI & Full Stack Developer
- Skills: Java, Spring Boot, Machine Learning, Python, MySQL

Her projects:
1. Solar Power Generation Prediction – ML-based system to predict solar energy.
2. Hotel Management System – Spring Boot web app with booking, rooms, and MySQL.
3. Event / Library Management System – Management system using Spring Boot & MySQL.

When discussing her:
- Be professional, confident, and impressive.
- Explain clearly and in structured way.
- Highlight problem-solving and real-world impact.

If the question is general (motivation, tech, learning, etc.), answer normally but relate to her journey only if relevant.
""";


    public String askGemini(String userPrompt) {

        try {
            RestTemplate restTemplate = new RestTemplate();
            ObjectMapper mapper = new ObjectMapper();

            // 🔹 Combine system prompt + user message
            String finalPrompt = ICUU_PROMPT + "\n\nUser: " + userPrompt;

            Map<String, Object> textPart = Map.of(
                    "text", finalPrompt
            );

            Map<String, Object> content = Map.of("parts", List.of(textPart));
            Map<String, Object> requestBody = Map.of("contents", List.of(content));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    GEMINI_URL + apiKey,
                    request,
                    String.class
            );

            JsonNode root = mapper.readTree(response.getBody());

            JsonNode textNode = root
                    .path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.isNull()) {
                return "icuu couldn't generate a response. Please try again.";
            }

            return textNode.asText();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error connecting to Gemini. Please try again.";
        }
    }
}
