package com.krikbuzz.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BallWebSocketHandler extends TextWebSocketHandler {

    private final BallRepository ballRepository;
    private final ObjectMapper objectMapper;

    private final Map<Long, Set<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    public BallWebSocketHandler(
            BallRepository ballRepository,
            ObjectMapper objectMapper) {
        this.ballRepository = ballRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        String query = session.getUri().getQuery();

        Long matchId = getParameter(query, "matchId");
        Integer since = getParameter(query, "since") == null
                ? 0
                : getParameter(query, "since").intValue();

        if (matchId == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        session.getAttributes().put("matchId", matchId);

        sessions.computeIfAbsent(
                matchId,
                key -> ConcurrentHashMap.newKeySet()
        ).add(session);

        // Send missed balls to reconnecting client
        List<Ball> missedBalls =
                ballRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                        matchId, since
                );

        for (Ball ball : missedBalls) {
            sendBall(session, ball);
        }

        System.out.println("WebSocket Connected: Match " + matchId);
    }

    public void broadcastBall(Ball ball) {

        Set<WebSocketSession> matchSessions =
                sessions.get(ball.getMatchId());

        System.out.println("Broadcasting Match ID: " + ball.getMatchId());

        if (matchSessions == null) {
            System.out.println("No WebSocket sessions found!");
            return;
        }

        System.out.println("Connected Clients: " + matchSessions.size());

        for (WebSocketSession session : matchSessions) {

            System.out.println("Sending Ball Seq: " + ball.getSeq());

            sendBall(session, ball);
        }
    }

    private void sendBall(WebSocketSession session, Ball ball) {

        try {
            if (session.isOpen()) {
                String json = objectMapper.writeValueAsString(
                        Map.of("type", "ball", "ball", ball)
                );

                synchronized (session) {
                    session.sendMessage(new TextMessage(json));
                }
            }
        } catch (IOException e) {
            System.out.println("WebSocket send error: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        Object matchId = session.getAttributes().get("matchId");

        if (matchId instanceof Long id) {
            Set<WebSocketSession> matchSessions = sessions.get(id);

            if (matchSessions != null) {
                matchSessions.remove(session);
            }
        }

        System.out.println("WebSocket Disconnected");
    }

    private Long getParameter(String query, String name) {

        if (query == null) {
            return null;
        }

        for (String parameter : query.split("&")) {
            String[] parts = parameter.split("=");

            if (parts.length == 2 && parts[0].equals(name)) {
                try {
                    return Long.parseLong(parts[1]);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }

        return null;
    }
}