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
import com.hazard.chemical.transport.dto.PersonnelQualificationVO;
import com.hazard.chemical.transport.dto.RouteOptionVO;
import com.hazard.chemical.transport.dto.TransportPlanApplyDTO;
import com.hazard.chemical.transport.dto.TransportPlanVO;
import com.hazard.chemical.transport.dto.TransportWaybillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

        List<PersonnelQualificationVO> driverQualifications = checkDriverQualification(dto.getDriverId());
        for (PersonnelQualificationVO qual : driverQualifications) {
            if (!qual.getValid()) {
                rejectReason.append("驾驶员").append(qual.getLicenseType()).append(": ").append(qual.getInvalidReason()).append(";");
            }
        }

        List<PersonnelQualificationVO> escortQualifications = checkEscortQualification(dto.getEscortId());
        for (PersonnelQualificationVO qual : escortQualifications) {
            if (!qual.getValid()) {
                rejectReason.append("押运员").append(qual.getLicenseType()).append(": ").append(qual.getInvalidReason()).append(";");
            }
        }

        double baseDistance = haversineDistance(
                dto.getOriginLatitude(), dto.getOriginLongitude(),
                dto.getDestLatitude(), dto.getDestLongitude()
        );

        Integer cargoHazardLevel = dto.getCargoHazardLevel();
        if (cargoHazardLevel == null) {
            cargoHazardLevel = 1;
        }

        String recommendedRoute = generateRecommendRoutes(baseDistance, cargoHazardLevel);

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

    public List<PersonnelQualificationVO> checkDriverQualification(Long driverId) {
        List<PersonnelQualificationVO> qualifications = new ArrayList<>();

        Personnel driver = personnelRepository.findById(driverId).orElse(null);
        if (driver == null) {
            qualifications.add(PersonnelQualificationVO.builder()
                    .licenseType("人员信息")
                    .valid(false)
                    .invalidReason("驾驶员不存在")
                    .build());
            return qualifications;
        }

        if (driver.getType() != Personnel.PersonnelType.DRIVER) {
            qualifications.add(PersonnelQualificationVO.builder()
                    .licenseType("人员类型")
                    .valid(false)
                    .invalidReason("该人员不是驾驶员类型")
                    .build());
        }

        qualifications.add(checkQualification("从业资格证", driver.getLicenseNumber(), driver.getLicenseExpireDate()));
        qualifications.add(checkQualification("危化品运输资格证", driver.getHazardousLicenseNumber(), driver.getHazardousLicenseExpireDate()));

        if (driver.getDriverLicenseType() == null || driver.getDriverLicenseType().isEmpty()) {
            qualifications.add(PersonnelQualificationVO.builder()
                    .licenseType("驾驶证")
                    .valid(false)
                    .invalidReason("驾驶证类型未配置")
                    .build());
        } else {
            qualifications.add(PersonnelQualificationVO.builder()
                    .licenseType("驾驶证")
                    .licenseNumber(driver.getDriverLicenseType())
                    .valid(true)
                    .build());
        }

        return qualifications;
    }

    public List<PersonnelQualificationVO> checkEscortQualification(Long escortId) {
        List<PersonnelQualificationVO> qualifications = new ArrayList<>();

        Personnel escort = personnelRepository.findById(escortId).orElse(null);
        if (escort == null) {
            qualifications.add(PersonnelQualificationVO.builder()
                    .licenseType("人员信息")
                    .valid(false)
                    .invalidReason("押运员不存在")
                    .build());
            return qualifications;
        }

        if (escort.getType() != Personnel.PersonnelType.ESCORT) {
            qualifications.add(PersonnelQualificationVO.builder()
                    .licenseType("人员类型")
                    .valid(false)
                    .invalidReason("该人员不是押运员类型")
                    .build());
        }

        PersonnelQualificationVO hazardousQual = checkQualification("危化品押运资格证", escort.getHazardousLicenseNumber(), escort.getHazardousLicenseExpireDate());
        qualifications.add(hazardousQual);

        return qualifications;
    }

    private PersonnelQualificationVO checkQualification(String licenseType, String licenseNumber, LocalDateTime expireDate) {
        if (licenseNumber == null || licenseNumber.isEmpty()) {
            return PersonnelQualificationVO.builder()
                    .licenseType(licenseType)
                    .valid(false)
                    .invalidReason(licenseType + "未配置")
                    .build();
        }

        if (expireDate == null) {
            return PersonnelQualificationVO.builder()
                    .licenseType(licenseType)
                    .licenseNumber(licenseNumber)
                    .valid(true)
                    .build();
        }

        if (expireDate.isBefore(LocalDateTime.now())) {
            return PersonnelQualificationVO.builder()
                    .licenseType(licenseType)
                    .licenseNumber(licenseNumber)
                    .licenseExpireDate(expireDate)
                    .valid(false)
                    .invalidReason(licenseType + "已过期")
                    .build();
        }

        return PersonnelQualificationVO.builder()
                .licenseType(licenseType)
                .licenseNumber(licenseNumber)
                .licenseExpireDate(expireDate)
                .valid(true)
                .build();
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

    private String generateRecommendRoutes(double baseDistance, int cargoHazardLevel) {
        List<RouteOptionVO> routes = new ArrayList<>();

        RouteOptionVO route1 = RouteOptionVO.builder()
                .name("最短路径")
                .distance(Math.round(baseDistance * 1.0 * 10.0) / 10.0)
                .duration((int) Math.round(baseDistance * 1.0 / 60 * 60))
                .routeType(RouteOptionVO.RouteType.SHORTEST)
                .restrictionInfo("白天限行危化品")
                .tollFee(0.0)
                .suitableCargoTypes(Arrays.asList("普通货物", "低危化学品"))
                .score(calculateRouteScore(60, cargoHazardLevel, RouteOptionVO.RouteType.SHORTEST))
                .build();
        routes.add(route1);

        RouteOptionVO route2 = RouteOptionVO.builder()
                .name("避限行路线")
                .distance(Math.round(baseDistance * 1.1 * 10.0) / 10.0)
                .duration((int) Math.round(baseDistance * 1.1 / 50 * 60))
                .routeType(RouteOptionVO.RouteType.AVOID_RESTRICTION)
                .restrictionInfo("无")
                .tollFee(0.0)
                .suitableCargoTypes(Arrays.asList("易燃易爆", "有毒有害", "腐蚀性", "危化品"))
                .score(calculateRouteScore(90, cargoHazardLevel, RouteOptionVO.RouteType.AVOID_RESTRICTION))
                .build();
        routes.add(route2);

        RouteOptionVO route3 = RouteOptionVO.builder()
                .name("高速优先")
                .distance(Math.round(baseDistance * 1.3 * 10.0) / 10.0)
                .duration((int) Math.round(baseDistance * 1.3 / 90 * 60))
                .routeType(RouteOptionVO.RouteType.HIGHWAY)
                .restrictionInfo("高速限行")
                .tollFee(Math.round(baseDistance * 1.3 * 0.5 * 100.0) / 100.0)
                .suitableCargoTypes(Arrays.asList("普通货物", "低危化学品"))
                .score(calculateRouteScore(75, cargoHazardLevel, RouteOptionVO.RouteType.HIGHWAY))
                .build();
        routes.add(route3);

        try {
            return objectMapper.writeValueAsString(routes);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private int calculateRouteScore(int baseScore, int cargoHazardLevel, RouteOptionVO.RouteType routeType) {
        int score = baseScore;

        if (cargoHazardLevel >= 3) {
            if (routeType == RouteOptionVO.RouteType.AVOID_RESTRICTION) {
                score += 10;
            } else if (routeType == RouteOptionVO.RouteType.SHORTEST) {
                score -= 15;
            } else if (routeType == RouteOptionVO.RouteType.HIGHWAY) {
                score -= 10;
            }
        } else if (cargoHazardLevel == 2) {
            if (routeType == RouteOptionVO.RouteType.AVOID_RESTRICTION) {
                score += 5;
            } else if (routeType == RouteOptionVO.RouteType.SHORTEST) {
                score -= 5;
            }
        }

        return Math.min(100, Math.max(0, score));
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
