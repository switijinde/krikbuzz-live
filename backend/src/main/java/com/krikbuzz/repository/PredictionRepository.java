
package com.krikbuzz.repository;

import com.krikbuzz.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PredictionRepository
        extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByMatchIdAndUserIdAndInningsAndOverNumber(
            Long matchId,
            Long userId,
            Integer innings,
            Integer overNumber
    );

    List<Prediction> findByMatchId(Long matchId);
}

