
package com.krikbuzz.controller;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.service.BallService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches/{matchId}/balls")
@CrossOrigin(origins = "*")
public class BallController {

    private final BallService ballService;

    public BallController(BallService ballService) {
        this.ballService = ballService;
    }

    // Get all balls after a sequence number
    @GetMapping
    public Map<String, Object> getBalls(
            @PathVariable Long matchId,
            @RequestParam(defaultValue = "0") Integer since) {

        List<Ball> balls = ballService.getBalls(matchId, since);

        return Map.of("balls", balls);
    }
}

