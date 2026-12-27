package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import org.springframework.stereotype.Service;

@Service
public class CommentaryService {

    private final GeminiService geminiService;

    public CommentaryService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public String generateCommentary(Ball ball) {

        if (ball == null) {
            return "Waiting for the next delivery.";
        }

        String prompt = """
                You are a professional live cricket commentator.

                Generate exciting, natural and short cricket commentary
                for the following delivery.

                Match details:
                Innings: %s
                Over: %s
                Ball: %s
                Batsman: %s
                Bowler: %s
                Runs scored: %s
                Wickets: %s
                Previous commentary: %s

                Rules:
                1. Write only 1 or 2 sentences.
                2. Make the commentary exciting and natural.
                3. If a wicket falls, clearly describe the dismissal.
                4. If 4 or 6 runs are scored, make it exciting.
                5. Never invent player names or match events.
                """.formatted(
                    ball.getInnings(),
                    ball.getOverNumber() + 1,
                    ball.getBallNumber(),
                    ball.getBatsman(),
                    ball.getBowler(),
                    ball.getRuns(),
                    ball.getWickets(),
                    ball.getCommentary()
                );

        try {
            return geminiService.generateAnswer(prompt);
        } catch (Exception e) {
            return "Live update: " + ball.getCommentary();
        }
    }
}