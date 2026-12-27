
package com.krikbuzz.service;

import com.krikbuzz.dto.PredictionRequest;
import com.krikbuzz.entity.AppUser;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.repository.AppUserRepository;
import com.krikbuzz.repository.PredictionRepository;

import org.springframework.stereotype.Service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final AppUserRepository userRepository;
    private final BallRepository ballRepository;

    public PredictionService(
            PredictionRepository predictionRepository,
            AppUserRepository userRepository, BallRepository ballRepository) {
        this.predictionRepository = predictionRepository;
        this.userRepository = userRepository;
        this.ballRepository = ballRepository;
    }

    public Prediction createPrediction(Long matchId, String email,
                                       PredictionRequest request) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Integer innings = request.getInnings();
        Integer over = request.getOver();
        String bucket = request.getBucket();

        if (innings == null || innings < 1 || innings > 2) {
            throw new IllegalArgumentException("Invalid innings");
        }

        if (over == null || over < 1 || over > 20) {
            throw new IllegalArgumentException("Invalid over");
        }

        if (!"0-5".equals(bucket)
                && !"6-10".equals(bucket)
                && !"11+".equals(bucket)) {
            throw new IllegalArgumentException("Invalid prediction bucket");
        }

        if (predictionRepository
                .findByMatchIdAndUserIdAndInningsAndOverNumber(
                        matchId, user.getId(), innings, over)
                .isPresent()) {
            throw new IllegalArgumentException(
                    "Prediction already submitted for this over");
        }

        Prediction prediction = new Prediction();

        prediction.setMatchId(matchId);
        prediction.setUserId(user.getId());
        prediction.setInnings(innings);
        prediction.setOverNumber(over);
        prediction.setBucket(bucket);

        return predictionRepository.save(prediction);
    }
    
    public List<Map<String, Object>> getLeaderboard(Long matchId) {

        List<Prediction> predictions =
                predictionRepository.findByMatchId(matchId);

        List<Ball> balls =
                ballRepository.findByMatchIdOrderBySeqAsc(matchId);

        Map<Long, Integer> scores = new HashMap<>();

        for (Prediction prediction : predictions) {
        	scores.putIfAbsent(prediction.getUserId(), 0);
            int totalRuns = 0;
            int legalBalls = 0;

            for (Ball ball : balls) {

                if (ball.getInnings().equals(prediction.getInnings())
                        && ball.getOverNumber() + 1
                        == prediction.getOverNumber()) {

                    totalRuns += ball.getRuns() == null ? 0 : ball.getRuns();

                    if (Boolean.TRUE.equals(ball.getLegalDelivery())) {
                        legalBalls++;
                    }
                }
            }

            // Score only after the over is completed
            if (legalBalls >= 6) {

                String actualBucket;

                if (totalRuns <= 5) {
                    actualBucket = "0-5";
                } else if (totalRuns <= 10) {
                    actualBucket = "6-10";
                } else {
                    actualBucket = "11+";
                }

                if (actualBucket.equals(prediction.getBucket())) {
                    scores.merge(prediction.getUserId(), 10, Integer::sum);
                }
            }
        }

        List<Map<String, Object>> leaderboard = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : scores.entrySet()) {

            AppUser user = userRepository.findById(entry.getKey())
                    .orElse(null);

            if (user != null) {
                Map<String, Object> row = new HashMap<>();
                row.put("name", user.getName());
                row.put("points", entry.getValue());

                leaderboard.add(row);
            }
        }

        leaderboard.sort((a, b) ->
                Integer.compare(
                        (Integer) b.get("points"),
                        (Integer) a.get("points")
                ));

        return leaderboard;
    }
    
}
