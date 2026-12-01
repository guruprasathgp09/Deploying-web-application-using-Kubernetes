package com.oraculum.repository;

import com.oraculum.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("SELECT q FROM Question q JOIN FETCH q.attribute WHERE q.active = true")
    List<Question> findAllActiveWithAttribute();

    Optional<Question> findByAttributeId(Long attributeId);

    List<Question> findTop15ByOrderByTimesAskedDesc();
}
