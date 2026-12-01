package com.oraculum.repository;

import com.oraculum.model.GameSession;
import com.oraculum.model.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameSessionRepository extends JpaRepository<GameSession, String> {
    long countByStatus(SessionStatus status);
}
