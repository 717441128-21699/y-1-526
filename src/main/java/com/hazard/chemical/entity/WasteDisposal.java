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
@Table(name = "waste_disposal")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class WasteDisposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enterprise_id")
    private Long enterpriseId;

    @Column(name = "disposal_no")
    private String disposalNo;

    @Column(name = "chemical_name")
    private String chemicalName;

    @Column(name = "waste_type")
    private String wasteType;

    @Column(name = "waste_quantity")
    private Double wasteQuantity;

    @Column(name = "disposal_enterprise_id")
    private Long disposalEnterpriseId;

    @Column(name = "transfer_no")
    private String transferNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DisposalStatus status;

    @Column(name = "matched_time")
    private LocalDateTime matchedTime;

    @Column(name = "transfer_time")
    private LocalDateTime transferTime;

    @Column(name = "disposal_time")
    private LocalDateTime disposalTime;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    public enum DisposalStatus {
        PENDING,
        MATCHED,
        IN_TRANSIT,
        DISPOSED
    }
}
