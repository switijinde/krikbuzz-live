
package com.krikbuzz.controller;

import com.krikbuzz.dto.PredictionRequest;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.service.PredictionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/{matchId}/predictions")
    public ResponseEntity<?> createPrediction(
            @PathVariable Long matchId,
            @RequestBody PredictionRequest request,
            Authentication authentication) {

        try {
            Prediction prediction = predictionService.createPrediction(
                    matchId,
                    authentication.getName(),
                    request
            );

            return ResponseEntity.ok(prediction);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    

@GetMapping("/{matchId}/leaderboard")
public ResponseEntity<?> getLeaderboard(@PathVariable Long matchId) {

    return ResponseEntity.ok(
            predictionService.getLeaderboard(matchId)
    );
}

}

