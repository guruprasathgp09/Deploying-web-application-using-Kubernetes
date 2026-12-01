package com.oraculum.repository;

import com.oraculum.model.GameAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GameAnswerRepository extends JpaRepository<GameAnswer, Long> {

    @Query("SELECT ga FROM GameAnswer ga JOIN FETCH ga.question JOIN FETCH ga.attribute WHERE ga.session.id = :sessionId ORDER BY ga.stepNumber ASC")
    List<GameAnswer> findBySessionIdOrderByStepNumberAsc(@Param("sessionId") String sessionId);

    Optional<GameAnswer> findFirstBySessionIdOrderByStepNumberDesc(String sessionId);

    Optional<GameAnswer> findBySessionIdAndAttributeId(String sessionId, Long attributeId);

    boolean existsBySessionIdAndAttributeId(String sessionId, Long attributeId);
}
