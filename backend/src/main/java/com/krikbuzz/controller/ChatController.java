
package com.krikbuzz.controller;

import com.krikbuzz.dto.ChatRequest;
import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.service.ChatService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{matchId}/chat")
    public ResponseEntity<?> sendMessage(
            @PathVariable Long matchId,
            @RequestBody ChatRequest request,
            Authentication authentication) {

        try {
            ChatMessage message = chatService.sendMessage(
                    matchId,
                    authentication.getName(),
                    request
            );

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(404)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{matchId}/chat")
    public ResponseEntity<List<ChatMessage>> getMessages(
            @PathVariable Long matchId) {

        return ResponseEntity.ok(
                chatService.getMessages(matchId)
        );
    }
}

