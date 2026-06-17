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
@Table(name = "chemical_usage")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ChemicalUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enterprise_id")
    private Long enterpriseId;

    @Column(name = "chemical_name")
    private String chemicalName;

    @Column(name = "apply_amount")
    private Double applyAmount;

    @Column(name = "historical_avg_usage")
    private Double historicalAvgUsage;

    @Column(name = "current_stock")
    private Double currentStock;

    @Column(name = "risk_reason")
    private String riskReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private UsageStatus status;

    @Column(name = "approver_id")
    private Long approverId;

    @Column(name = "approver_name")
    private String approverName;

    @Column(name = "approve_time")
    private LocalDateTime approveTime;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    public enum UsageStatus {
        PENDING,
        APPROVED,
        REJECTED,
        EXCESS_WARNING
    }
}
