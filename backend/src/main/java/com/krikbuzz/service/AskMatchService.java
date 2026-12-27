
package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class AskMatchService {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final GeminiService geminiService;

    public AskMatchService(
            BallRepository ballRepository,
            MatchRepository matchRepository,
            GeminiService geminiService) {

        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.geminiService = geminiService;
    }

    public String answerQuestion(Long matchId, String question) {

        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty");
        }

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Match not found"));

        List<Ball> balls =
                ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        if (balls.isEmpty()) {
            return "No match data is available yet.";
        }

        int totalRuns = 0;
        int totalWickets = 0;
        int legalBalls = 0;

        for (Ball ball : balls) {
            totalRuns += ball.getRuns() == null ? 0 : ball.getRuns();
            totalWickets += ball.getWickets() == null ? 0 : ball.getWickets();

            if (Boolean.TRUE.equals(ball.getLegalDelivery())) {
                legalBalls++;
            }
        }

        int overs = legalBalls / 6;
        int remainingBalls = legalBalls % 6;

        Ball latestBall = balls.get(balls.size() - 1);

        String score = totalRuns + "/" + totalWickets;
        String overText = overs + "." + remainingBalls;

        String matchContext =
                "Match: " + match.getName() +
                "\nTeam A: " + match.getTeamA() +
                "\nTeam B: " + match.getTeamB() +
                "\nStatus: " + match.getStatus() +
                "\nCurrent score: " + score +
                "\nOvers: " + overText +
                "\nLatest commentary: " + latestBall.getCommentary();

        String prompt = """
                You are Krikbuzz Live Cricket AI Assistant.
                Answer using ONLY the match information below.
                Never invent scores, players or match events.
                Give short and clear answers.

                MATCH INFORMATION:
                """ + matchContext +
                "\n\nUSER QUESTION:\n" + question;

        try {
            return geminiService.generateAnswer(prompt);

        } catch (Exception e) {
            System.out.println(
                    "Gemini unavailable. Using database fallback.");
            return generateFallbackAnswer(
                    match, question, score, overText, latestBall);
        }
    }

    private String generateFallbackAnswer(
            Match match,
            String question,
            String score,
            String overText,
            Ball latestBall) {

        String q = question.toLowerCase(Locale.ROOT);

        if (q.contains("team") || q.contains("playing")
                || q.contains("versus") || q.contains("vs")) {

            return match.getTeamA() + " and " + match.getTeamB()
                    + " are playing.";
        }

        if (q.contains("score") || q.contains("run")
                || q.contains("wicket")) {

            return "Current score: " + score
                    + " in " + overText + " overs.";
        }

        if (q.contains("over")) {
            return "Overs completed: " + overText + ".";
        }

        if (q.contains("latest") || q.contains("last ball")
                || q.contains("commentary")) {

            return "Latest update: " + latestBall.getCommentary();
        }

        return "Match: " + match.getName()
                + ". Current score: " + score
                + " in " + overText
                + " overs. Teams: " + match.getTeamA()
                + " vs " + match.getTeamB()
                + ". AI service is temporarily unavailable.";
    }
}
