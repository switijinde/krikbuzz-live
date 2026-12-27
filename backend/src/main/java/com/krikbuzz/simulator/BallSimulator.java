
package com.krikbuzz.simulator;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.websocket.BallWebSocketHandler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class BallSimulator {

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final BallWebSocketHandler webSocketHandler;

    private final Random random = new Random();

    public BallSimulator(
            BallRepository ballRepository,
            MatchRepository matchRepository,
            BallWebSocketHandler webSocketHandler) {

        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.webSocketHandler = webSocketHandler;
    }

    @Scheduled(fixedRate = 3000)
    public void simulateBall() {

        List<Match> matches = matchRepository.findAll();

        if (matches.isEmpty()) {
            return;
        }

        Match match = matches.get(0);

        List<Ball> previousBalls =
                ballRepository.findByMatchIdOrderBySeqAsc(match.getId());

        int nextSeq = previousBalls.stream()
                .mapToInt(Ball::getSeq)
                .max()
                .orElse(0) + 1;

        int legalBalls = (int) previousBalls.stream()
                .filter(ball -> Boolean.TRUE.equals(ball.getLegalDelivery()))
                .count();

        int wickets = previousBalls.stream()
                .mapToInt(ball -> ball.getWickets() == null ? 0 : ball.getWickets())
                .sum();

        // Stop after 20 overs or 10 wickets
        if (legalBalls >= 120 || wickets >= 10) {
            System.out.println("Innings completed!");
            return;
        }

        Ball ball = new Ball();

        ball.setMatchId(match.getId());
        ball.setSeq(nextSeq);
        ball.setInnings(1);
        ball.setOverNumber(legalBalls / 6);
        ball.setBallNumber((legalBalls % 6) + 1);
        ball.setBatsman("Indian Batsman");
        ball.setBowler("Australian Bowler");

        int[] possibleRuns = {0, 1, 2, 3, 4, 6};
        int runs = possibleRuns[random.nextInt(possibleRuns.length)];

        ball.setRuns(runs);

        // Simulate occasional wickets
        int wicket = random.nextInt(15) == 0 ? 1 : 0;

        if (wickets >= 9) {
            wicket = 0;
        }

        ball.setWickets(wicket);
        ball.setLegalDelivery(true);

        ball.setCommentary(
                wicket == 1
                        ? "WICKET! Indian batsman is out."
                        : "Ball " + nextSeq + " - " + runs + " runs scored."
        );

        Ball savedBall = ballRepository.save(ball);

        webSocketHandler.broadcastBall(savedBall);

        System.out.println("New Ball Broadcast: Seq = " + nextSeq);
    }
}
