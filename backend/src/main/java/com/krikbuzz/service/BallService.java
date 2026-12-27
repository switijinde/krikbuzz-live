
package com.krikbuzz.service;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.repository.BallRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BallService {

    private final BallRepository ballRepository;

    public BallService(BallRepository ballRepository) {
        this.ballRepository = ballRepository;
    }

    public List<Ball> getBalls(Long matchId, Integer since) {
        return ballRepository
                .findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, since);
    }

    public List<Ball> getAllBalls(Long matchId) {
        return ballRepository.findByMatchIdOrderBySeqAsc(matchId);
    }

    public Ball saveBall(Ball ball) {
        return ballRepository.save(ball);
    }
}

