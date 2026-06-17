package com.hazard.chemical.transport.dto;

import com.hazard.chemical.entity.TransportPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportPlanVO {

    private Long id;

    private Long enterpriseId;

    private String planNo;

    private String chemicalName;

    private String chemicalType;

    private Double weight;

    private String origin;

    private String destination;

    private Double originLongitude;

    private Double originLatitude;

    private Double destLongitude;

    private Double destLatitude;

    private LocalDateTime departureTime;

    private LocalDateTime estimatedArrivalTime;

    private Long vehicleId;

    private String vehiclePlate;

    private Long driverId;

    private Long escortId;

    private String recommendedRoute;

    private TransportPlan.PlanStatus status;

    private String rejectReason;

    private LocalDateTime createTime;
}
