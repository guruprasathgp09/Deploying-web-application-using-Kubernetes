package com.oraculum.gke.repository;

import com.oraculum.gke.model.AttributeMappingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AttributeMappingRuleRepository extends JpaRepository<AttributeMappingRule, Long> {
    @Query("SELECT am FROM AttributeMappingRule am JOIN FETCH am.attribute WHERE am.active = true")
    List<AttributeMappingRule> findAllActiveWithAttribute();
}
