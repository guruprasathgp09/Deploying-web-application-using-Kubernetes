package com.oraculum.gke.repository;

import com.oraculum.gke.model.DataSourceConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DataSourceConfigRepository extends JpaRepository<DataSourceConfig, Long> {
    Optional<DataSourceConfig> findByCode(String code);
    List<DataSourceConfig> findByEnabledTrueOrderByIdAsc();
}
