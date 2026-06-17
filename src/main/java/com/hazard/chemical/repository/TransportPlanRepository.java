package com.hazard.chemical.repository;

import com.hazard.chemical.entity.TransportPlan;
import com.hazard.chemical.entity.TransportPlan.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransportPlanRepository extends JpaRepository<TransportPlan, Long> {

    List<TransportPlan> findByEnterpriseId(Long enterpriseId);

    List<TransportPlan> findByStatus(PlanStatus status);

    TransportPlan findByPlanNo(String planNo);

    Long countByStatus(PlanStatus status);
}
