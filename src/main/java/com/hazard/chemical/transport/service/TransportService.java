package com.hazard.chemical.transport.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.entity.Personnel;
import com.hazard.chemical.entity.TransportPlan;
import com.hazard.chemical.entity.TransportWaybill;
import com.hazard.chemical.repository.PersonnelRepository;
import com.hazard.chemical.repository.TransportPlanRepository;
import com.hazard.chemical.repository.TransportWaybillRepository;
import com.hazard.chemical.transport.dto.TransportPlanApplyDTO;
import com.hazard.chemical.transport.dto.TransportPlanVO;
import com.hazard.chemical.transport.dto.TransportWaybillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransportService {

    private final TransportPlanRepository transportPlanRepository;
    private final TransportWaybillRepository transportWaybillRepository;
    private final PersonnelRepository personnelRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public TransportPlanVO applyPlan(TransportPlanApplyDTO dto) {
        StringBuilder rejectReason = new StringBuilder();

        Personnel driver = verifyPersonnelQualification(dto.getDriverId());
        if (driver == null) {
            rejectReason.append("驾驶员不存在;");
        } else if (driver.getLicenseExpireDate() != null && driver.getLicenseExpireDate().isBefore(LocalDateTime.now())) {
            rejectReason.append("驾驶员资质已过期;");
        }

        Personnel escort = verifyPersonnelQualification(dto.getEscortId());
        if (escort == null) {
            rejectReason.append("押运员不存在;");
        } else if (escort.getLicenseExpireDate() != null && escort.getLicenseExpireDate().isBefore(LocalDateTime.now())) {
            rejectReason.append("押运员资质已过期;");
        }

        double baseDistance = haversineDistance(
                dto.getOriginLatitude(), dto.getOriginLongitude(),
                dto.getDestLatitude(), dto.getDestLongitude()
        );

        String recommendedRoute = generateRecommendRoutes(baseDistance);

        LocalDateTime estimatedArrivalTime = dto.getDepartureTime().plusMinutes((long) (baseDistance / 60 * 60));

        TransportPlan plan = TransportPlan.builder()
                .enterpriseId(dto.getEnterpriseId())
                .planNo("YS" + System.currentTimeMillis())
                .chemicalName(dto.getChemicalName())
                .chemicalType(dto.getChemicalType())
                .weight(dto.getWeight())
                .origin(dto.getOrigin())
                .destination(dto.getDestination())
                .originLongitude(dto.getOriginLongitude())
                .originLatitude(dto.getOriginLatitude())
                .destLongitude(dto.getDestLongitude())
                .destLatitude(dto.getDestLatitude())
                .departureTime(dto.getDepartureTime())
                .estimatedArrivalTime(estimatedArrivalTime)
                .vehiclePlate(dto.getVehiclePlate())
                .driverId(dto.getDriverId())
                .escortId(dto.getEscortId())
                .recommendedRoute(recommendedRoute)
                .status(rejectReason.length() > 0 ? TransportPlan.PlanStatus.REJECTED : TransportPlan.PlanStatus.PENDING)
                .rejectReason(rejectReason.length() > 0 ? rejectReason.toString() : null)
                .build();

        TransportPlan saved = transportPlanRepository.save(plan);
        return convertToPlanVO(saved);
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(R * c * 10.0) / 10.0;
    }

    private String generateRecommendRoutes(double baseDistance) {
        List<Map<String, Object>> routes = new ArrayList<>();

        Map<String, Object> route1 = new HashMap<>();
        route1.put("name", "路线1");
        route1.put("distance", Math.round(baseDistance * 1.0 * 10.0) / 10.0);
        route1.put("duration", (int) Math.round(baseDistance * 1.0 / 60 * 60));
        route1.put("description", "最短路径");
        routes.add(route1);

        Map<String, Object> route2 = new HashMap<>();
        route2.put("name", "路线2");
        route2.put("distance", Math.round(baseDistance * 1.1 * 10.0) / 10.0);
        route2.put("duration", (int) Math.round(baseDistance * 1.1 / 50 * 60));
        route2.put("description", "避开限行");
        routes.add(route2);

        Map<String, Object> route3 = new HashMap<>();
        route3.put("name", "路线3");
        route3.put("distance", Math.round(baseDistance * 1.3 * 10.0) / 10.0);
        route3.put("duration", (int) Math.round(baseDistance * 1.3 / 100 * 60));
        route3.put("description", "走高速");
        routes.add(route3);

        try {
            return objectMapper.writeValueAsString(routes);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private Personnel verifyPersonnelQualification(Long personnelId) {
        if (personnelId == null) {
            return null;
        }
        return personnelRepository.findById(personnelId).orElse(null);
    }

    public List<TransportPlanVO> listPlansByEnterprise(Long enterpriseId) {
        return transportPlanRepository.findByEnterpriseId(enterpriseId)
                .stream()
                .map(this::convertToPlanVO)
                .collect(Collectors.toList());
    }

    public List<TransportPlanVO> listPlansByStatus(TransportPlan.PlanStatus status) {
        return transportPlanRepository.findByStatus(status)
                .stream()
                .map(this::convertToPlanVO)
                .collect(Collectors.toList());
    }

    public TransportPlanVO getPlanById(Long id) {
        TransportPlan plan = transportPlanRepository.findById(id)
                .orElseThrow(() -> new BusinessException("运输计划不存在"));
        return convertToPlanVO(plan);
    }

    @Transactional
    public TransportPlanVO approvePlan(Long planId, Boolean approved) {
        TransportPlan plan = transportPlanRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("运输计划不存在"));

        if (Boolean.TRUE.equals(approved)) {
            plan.setStatus(TransportPlan.PlanStatus.APPROVED);
            plan.setRejectReason(null);

            Personnel driver = personnelRepository.findById(plan.getDriverId()).orElse(null);
            Personnel escort = personnelRepository.findById(plan.getEscortId()).orElse(null);

            TransportWaybill waybill = TransportWaybill.builder()
                    .planId(plan.getId())
                    .waybillNo("YD" + System.currentTimeMillis())
                    .vehiclePlate(plan.getVehiclePlate())
                    .driverName(driver != null ? driver.getName() : null)
                    .escortName(escort != null ? escort.getName() : null)
                    .actualDepartureTime(LocalDateTime.now())
                    .status(TransportWaybill.WaybillStatus.IN_TRANSIT)
                    .build();
            transportWaybillRepository.save(waybill);
        } else {
            plan.setStatus(TransportPlan.PlanStatus.REJECTED);
            if (plan.getRejectReason() == null) {
                plan.setRejectReason("审核未通过");
            }
        }

        TransportPlan saved = transportPlanRepository.save(plan);
        return convertToPlanVO(saved);
    }

    public TransportWaybillVO getWaybillById(Long id) {
        TransportWaybill waybill = transportWaybillRepository.findById(id)
                .orElseThrow(() -> new BusinessException("运单不存在"));
        return convertToWaybillVO(waybill);
    }

    public List<TransportWaybillVO> listWaybillsByStatus(TransportWaybill.WaybillStatus status) {
        return transportWaybillRepository.findByStatus(status)
                .stream()
                .map(this::convertToWaybillVO)
                .collect(Collectors.toList());
    }

    private TransportPlanVO convertToPlanVO(TransportPlan plan) {
        return TransportPlanVO.builder()
                .id(plan.getId())
                .enterpriseId(plan.getEnterpriseId())
                .planNo(plan.getPlanNo())
                .chemicalName(plan.getChemicalName())
                .chemicalType(plan.getChemicalType())
                .weight(plan.getWeight())
                .origin(plan.getOrigin())
                .destination(plan.getDestination())
                .originLongitude(plan.getOriginLongitude())
                .originLatitude(plan.getOriginLatitude())
                .destLongitude(plan.getDestLongitude())
                .destLatitude(plan.getDestLatitude())
                .departureTime(plan.getDepartureTime())
                .estimatedArrivalTime(plan.getEstimatedArrivalTime())
                .vehicleId(plan.getVehicleId())
                .vehiclePlate(plan.getVehiclePlate())
                .driverId(plan.getDriverId())
                .escortId(plan.getEscortId())
                .recommendedRoute(plan.getRecommendedRoute())
                .status(plan.getStatus())
                .rejectReason(plan.getRejectReason())
                .createTime(plan.getCreateTime())
                .build();
    }

    private TransportWaybillVO convertToWaybillVO(TransportWaybill waybill) {
        return TransportWaybillVO.builder()
                .id(waybill.getId())
                .planId(waybill.getPlanId())
                .waybillNo(waybill.getWaybillNo())
                .vehiclePlate(waybill.getVehiclePlate())
                .driverName(waybill.getDriverName())
                .escortName(waybill.getEscortName())
                .actualDepartureTime(waybill.getActualDepartureTime())
                .actualArrivalTime(waybill.getActualArrivalTime())
                .status(waybill.getStatus())
                .createTime(waybill.getCreateTime())
                .build();
    }
}
