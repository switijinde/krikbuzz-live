
package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScoreboardService {

    private final BallRepository ballRepository;

    public ScoreboardService(BallRepository ballRepository) {
        this.ballRepository = ballRepository;
    }

    public Map<String, Object> getScoreboard(Long matchId) {

        List<Ball> balls =
                ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        int runs = 0;
        int wickets = 0;
        int legalBalls = 0;

        for (Ball ball : balls) {

            runs += ball.getRuns() == null ? 0 : ball.getRuns();

            wickets += ball.getWickets() == null ? 0 : ball.getWickets();

            if (Boolean.TRUE.equals(ball.getLegalDelivery())) {
                legalBalls++;
            }
        }

        int completedOvers = legalBalls / 6;
        int remainingBalls = legalBalls % 6;

        String overs = completedOvers + "." + remainingBalls;

        double runRate = legalBalls == 0
                ? 0.0
                : (runs * 6.0) / legalBalls;

        Map<String, Object> response = new HashMap<>();

        response.put("matchId", matchId);
        response.put("runs", runs);
        response.put("wickets", wickets);
        response.put("overs", overs);
        response.put("runRate", Math.round(runRate * 100.0) / 100.0);

        return response;
    }
}
