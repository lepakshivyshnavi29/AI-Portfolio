package com.vyshnavi.aiportfolio;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AIController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/ask-ai")
    public Map<String, String> askAI(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        String reply = geminiService.askGemini(userMessage);
        return Map.of("reply", reply);
    }
}
