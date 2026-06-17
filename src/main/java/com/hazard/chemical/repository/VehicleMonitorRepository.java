package com.hazard.chemical.repository;

import com.hazard.chemical.entity.VehicleMonitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleMonitorRepository extends JpaRepository<VehicleMonitor, Long> {

    List<VehicleMonitor> findByWaybillId(Long waybillId);

    List<VehicleMonitor> findByVehiclePlate(String vehiclePlate);

    List<VehicleMonitor> findByWaybillIdAndReportTimeBetween(Long waybillId, LocalDateTime start, LocalDateTime end);

    Optional<VehicleMonitor> findTopByWaybillIdOrderByReportTimeDesc(Long waybillId);
}
