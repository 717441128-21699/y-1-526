package com.hazard.chemical.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "license_permit")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class LicensePermit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enterprise_id")
    private Long enterpriseId;

    @Column(name = "apply_no")
    private String applyNo;

    @Column(name = "chemical_name")
    private String chemicalName;

    @Column(name = "chemical_type")
    private String chemicalType;

    @Column(name = "production_scale")
    private String productionScale;

    @Column(name = "process_desc")
    private String processDesc;

    @Column(name = "storage_capacity")
    private String storageCapacity;

    @Column(name = "risk_assessment")
    private Integer riskAssessment;

    @Column(name = "surrounding_sensitive_points")
    private Integer surroundingSensitivePoints;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level")
    private RiskLevel riskLevel;

    @Column(name = "recommend_conditions")
    private String recommendConditions;

    @Column(name = "permit_conditions")
    private String permitConditions;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PermitStatus status;

    @Column(name = "permit_no")
    private String permitNo;

    @Column(name = "expire_date")
    private LocalDateTime expireDate;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH,
        EXTREME
    }

    public enum PermitStatus {
        PENDING,
        APPROVED,
        REJECTED,
        REVOKED
    }
}
