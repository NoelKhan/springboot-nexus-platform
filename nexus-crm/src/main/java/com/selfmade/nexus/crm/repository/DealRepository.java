package com.selfmade.nexus.crm.repository;

import com.selfmade.nexus.crm.entity.Deal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface DealRepository extends JpaRepository<Deal, UUID> {

    List<Deal> findByOwnerIdOrderByCreatedAtDesc(String ownerId);

    List<Deal> findByOwnerIdAndStage(String ownerId, Deal.DealStage stage);

    /** Pipeline value: sum of deal values grouped by stage */
    @Query("SELECT d.stage, SUM(d.value) FROM Deal d WHERE d.ownerId = :ownerId GROUP BY d.stage")
    List<Object[]> pipelineValueByStage(String ownerId);
}
