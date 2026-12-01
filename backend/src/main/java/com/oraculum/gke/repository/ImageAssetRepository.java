package com.oraculum.gke.repository;

import com.oraculum.gke.model.ImageAsset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImageAssetRepository extends JpaRepository<ImageAsset, Long> {
    List<ImageAsset> findByEntityId(Long entityId);
    long countByBrokenTrue();
    boolean existsByImageHash(String imageHash);
}
