package com.oraculum.gke.repository;

import com.oraculum.gke.model.EntityAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EntityAttributeRepository extends JpaRepository<EntityAttribute, Long> {

    @Query("SELECT ea FROM EntityAttribute ea JOIN FETCH ea.attribute WHERE ea.entity.id = :entityId ORDER BY ea.attribute.code ASC")
    List<EntityAttribute> findByEntityIdWithAttribute(@Param("entityId") Long entityId);

    Optional<EntityAttribute> findByEntityIdAndAttributeId(Long entityId, Long attributeId);

    long countByEntityId(Long entityId);

    long countByVerificationStatus(String status);
}
