package com.krikbuzz.controller;

import com.krikbuzz.dto.AskRequest;
import com.krikbuzz.dto.AskResponse;
import com.krikbuzz.service.AskMatchService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class AskController {

    private final AskMatchService askMatchService;

    public AskController(AskMatchService askMatchService) {
        this.askMatchService = askMatchService;
    }

    @PostMapping("/{matchId}/ask")
    public ResponseEntity<?> askQuestion(
            @PathVariable Long matchId,
            @RequestBody AskRequest request) {

        try {
            String answer = askMatchService.answerQuestion(
                    matchId,
                    request.getQuestion()
            );

            return ResponseEntity.ok(new AskResponse(answer));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to process your question.");
        }
    }
}
