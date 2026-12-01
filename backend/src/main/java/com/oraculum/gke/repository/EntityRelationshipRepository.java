package com.oraculum.gke.repository;

import com.oraculum.gke.model.EntityRelationship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntityRelationshipRepository extends JpaRepository<EntityRelationship, Long> {
    List<EntityRelationship> findBySourceEntityId(Long sourceEntityId);
}
