package com.hazard.chemical.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transport_plan")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class TransportPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enterprise_id")
    private Long enterpriseId;

    @Column(name = "plan_no")
    private String planNo;

    @Column(name = "chemical_name")
    private String chemicalName;

    @Column(name = "chemical_type")
    private String chemicalType;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "origin")
    private String origin;

    @Column(name = "destination")
    private String destination;

    @Column(name = "origin_longitude")
    private Double originLongitude;

    @Column(name = "origin_latitude")
    private Double originLatitude;

    @Column(name = "dest_longitude")
    private Double destLongitude;

    @Column(name = "dest_latitude")
    private Double destLatitude;

    @Column(name = "departure_time")
    private LocalDateTime departureTime;

    @Column(name = "estimated_arrival_time")
    private LocalDateTime estimatedArrivalTime;

    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "vehicle_plate")
    private String vehiclePlate;

    @Column(name = "driver_id")
    private Long driverId;

    @Column(name = "escort_id")
    private Long escortId;

    @Column(name = "recommended_route", columnDefinition = "JSON")
    private String recommendedRoute;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PlanStatus status;

    @Column(name = "reject_reason")
    private String rejectReason;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    public enum PlanStatus {
        PENDING,
        APPROVED,
        REJECTED,
        COMPLETED
    }
}
