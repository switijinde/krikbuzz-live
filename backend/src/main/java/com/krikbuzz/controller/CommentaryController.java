
package com.krikbuzz.controller;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.service.CommentaryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class CommentaryController {

    private final BallRepository ballRepository;
    private final CommentaryService commentaryService;

    public CommentaryController(
            BallRepository ballRepository,
            CommentaryService commentaryService) {

        this.ballRepository = ballRepository;
        this.commentaryService = commentaryService;
    }

    @GetMapping("/{matchId}/commentary")
    public ResponseEntity<?> getCommentary(
            @PathVariable Long matchId) {

        var balls = ballRepository
                .findByMatchIdOrderBySeqAsc(matchId);

        if (balls.isEmpty()) {
            return ResponseEntity.ok(
                    "No ball data available yet."
            );
        }

        Ball latestBall = balls.get(balls.size() - 1);

        String commentary = commentaryService
                .generateCommentary(latestBall);

        return ResponseEntity.ok(
                java.util.Map.of("commentary", commentary)
        );
    }
}
