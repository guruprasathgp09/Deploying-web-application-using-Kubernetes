package com.oraculum.repository;

import com.oraculum.model.Candidate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    @Query("SELECT c FROM Candidate c JOIN FETCH c.category WHERE c.verified = true")
    List<Candidate> findAllVerifiedWithCategory();

    @Query("SELECT c FROM Candidate c JOIN FETCH c.category WHERE c.verified = true AND c.category.id = :categoryId")
    List<Candidate> findVerifiedByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT c FROM Candidate c JOIN FETCH c.category WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :q, '%')) ORDER BY c.popularityScore DESC")
    List<Candidate> searchByKeyword(@Param("q") String keyword, Pageable pageable);

    @Query("SELECT c FROM Candidate c JOIN FETCH c.category WHERE c.category.id = :categoryId AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY c.popularityScore DESC")
    List<Candidate> searchByCategoryAndKeyword(@Param("categoryId") Long categoryId, @Param("q") String keyword, Pageable pageable);

    Optional<Candidate> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsByNameIgnoreCase(String name);

    long countByVerifiedTrue();

    long countByCategoryIdAndVerifiedTrue(Long categoryId);

    List<Candidate> findTop10ByOrderByTimesGuessedDescPopularityScoreDesc();
}
