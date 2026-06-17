package com.hazard.chemical.repository;

import com.hazard.chemical.entity.TransportWaybill;
import com.hazard.chemical.entity.TransportWaybill.WaybillStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransportWaybillRepository extends JpaRepository<TransportWaybill, Long> {

    List<TransportWaybill> findByPlanId(Long planId);

    TransportWaybill findByWaybillNo(String waybillNo);

    List<TransportWaybill> findByStatus(WaybillStatus status);

    Long countByStatus(WaybillStatus status);
}
