package com.krikbuzz.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client;

    public GeminiService() {
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            this.client = null;
        } else {
            this.client = Client.builder()
                    .apiKey(apiKey)
                    .build();
        }
    }

    public String generateAnswer(String prompt) {
        if (client == null) {
            return "AI service is temporarily unavailable. Please try again later.";
        }

        try {
            GenerateContentResponse response =
                    client.models.generateContent(
                            "gemini-3.8-flash",
                            prompt,
                            null
                    );

            String answer = response.text();

            if (answer == null || answer.isBlank()) {
                return "Sorry, I could not generate an answer.";
            }

            return answer.trim();

        } catch (Exception e) {
            return "AI service is temporarily unavailable. Please try again later.";
        }
    }
}