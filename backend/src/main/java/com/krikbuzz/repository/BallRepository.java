
package com.krikbuzz.repository;

import com.krikbuzz.entity.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BallRepository extends JpaRepository<Ball, Long> {

    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
            Long matchId,
            Integer seq
    );

    List<Ball> findByMatchIdOrderBySeqAsc(Long matchId);

}

