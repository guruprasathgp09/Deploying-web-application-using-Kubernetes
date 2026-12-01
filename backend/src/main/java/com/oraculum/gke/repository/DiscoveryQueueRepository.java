package com.oraculum.gke.repository;

import com.oraculum.gke.model.DiscoveryQueueItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscoveryQueueRepository extends JpaRepository<DiscoveryQueueItem, Long> {
    List<DiscoveryQueueItem> findTop25ByStatusOrderByPriorityDescCreatedAtAsc(String status);
    long countByStatus(String status);
}
