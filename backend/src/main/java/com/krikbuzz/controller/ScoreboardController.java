
package com.krikbuzz.controller;

import com.krikbuzz.service.ScoreboardService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "*")
public class ScoreboardController {

    private final ScoreboardService scoreboardService;

    public ScoreboardController(ScoreboardService scoreboardService) {
        this.scoreboardService = scoreboardService;
    }

    @GetMapping("/{matchId}/scoreboard")
    public Map<String, Object> getScoreboard(
            @PathVariable Long matchId) {

        return scoreboardService.getScoreboard(matchId);
    }
}
