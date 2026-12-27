
package com.krikbuzz.service;

import com.krikbuzz.dto.ChatRequest;
import com.krikbuzz.entity.AppUser;
import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.repository.AppUserRepository;
import com.krikbuzz.repository.ChatMessageRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ChatService {

    private final ChatMessageRepository chatRepository;
    private final AppUserRepository userRepository;
    private final ChatModerationService moderationService;

    private final ConcurrentMap<Long, Deque<Long>> messageTimestamps =
            new ConcurrentHashMap<>();

    public ChatService(
            ChatMessageRepository chatRepository,
            AppUserRepository userRepository,
            ChatModerationService moderationService) {

        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.moderationService = moderationService;
    }

    public ChatMessage sendMessage(
            Long matchId,
            String email,
            ChatRequest request) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        String messageText = request.getText();

        if (messageText == null || messageText.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty");
        }

        if (messageText.length() > 500) {
            throw new IllegalArgumentException(
                    "Message is too long");
        }

        // Check message moderation
        if (!moderationService.isMessageAllowed(messageText)) {
            throw new IllegalArgumentException(
                    "Message blocked by moderation");
        }

        // Check rate limit
        checkRateLimit(user.getId());

        ChatMessage message = new ChatMessage();

        message.setMatchId(matchId);
        message.setUserId(user.getId());
        message.setUserName(user.getName());
        message.setText(messageText.trim());

        return chatRepository.save(message);
    }

    public List<ChatMessage> getMessages(Long matchId) {
        return chatRepository.findByMatchIdOrderByCreatedAtAsc(matchId);
    }

    private void checkRateLimit(Long userId) {

        long currentTime = System.currentTimeMillis();
        long oneMinute = 60 * 1000;

        Deque<Long> timestamps = messageTimestamps.computeIfAbsent(
                userId,
                key -> new ArrayDeque<>()
        );

        synchronized (timestamps) {

            while (!timestamps.isEmpty()
                    && currentTime - timestamps.peekFirst() >= oneMinute) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= 5) {
                throw new IllegalArgumentException(
                        "Rate limit exceeded. Try again after one minute.");
            }

            timestamps.addLast(currentTime);
        }
    }
}
