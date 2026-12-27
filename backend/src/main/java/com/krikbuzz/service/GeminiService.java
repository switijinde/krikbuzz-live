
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
            throw new IllegalStateException(
                    "GEMINI_API_KEY environment variable is missing"
            );
        }

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String generateAnswer(String prompt) {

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
    }
}
