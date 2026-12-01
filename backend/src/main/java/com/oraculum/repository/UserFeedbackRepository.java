package com.oraculum.repository;

import com.oraculum.model.ModerationStatus;
import com.oraculum.model.UserFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Long> {
    List<UserFeedback> findByModerationStatusOrderByCreatedAtDesc(ModerationStatus status);
    long countByModerationStatus(ModerationStatus status);
}
