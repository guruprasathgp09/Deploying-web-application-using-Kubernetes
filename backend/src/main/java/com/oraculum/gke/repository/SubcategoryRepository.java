package com.oraculum.gke.repository;

import com.oraculum.gke.model.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    List<Subcategory> findByCategoryIdOrderByNameAsc(Long categoryId);
    Optional<Subcategory> findBySlug(String slug);
}
