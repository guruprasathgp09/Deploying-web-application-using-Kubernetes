package com.oraculum.gke.repository;

import com.oraculum.gke.model.EntityAlias;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntityAliasRepository extends JpaRepository<EntityAlias, Long> {
    List<EntityAlias> findByEntityId(Long entityId);
    List<EntityAlias> findByAliasNameIgnoreCase(String aliasName);
    boolean existsByEntityIdAndAliasNameIgnoreCase(Long entityId, String aliasName);
}
