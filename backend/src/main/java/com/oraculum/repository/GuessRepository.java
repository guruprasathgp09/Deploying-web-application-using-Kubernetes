package com.oraculum.repository;

import com.oraculum.model.Guess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GuessRepository extends JpaRepository<Guess, Long> {

    List<Guess> findBySessionIdOrderByQuestionNumberDesc(String sessionId);

    Optional<Guess> findFirstBySessionIdOrderByCreatedAtDesc(String sessionId);

    long countByIsCorrectTrue();

    long countByIsCorrectFalse();

    long countByIsCorrectIsNotNull();

    @Query("SELECT g FROM Guess g JOIN FETCH g.candidate c JOIN FETCH c.category WHERE g.confidence < :threshold ORDER BY g.createdAt DESC")
    List<Guess> findLowConfidenceGuesses(@Param("threshold") double threshold);
}
