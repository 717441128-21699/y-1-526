package com.hazard.chemical.permit.dto;

import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.LicensePermit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LicensePermitVO {

    private Long id;

    private Long enterpriseId;

    private String applyNo;

    private String chemicalName;

    private String chemicalType;

    private String productionScale;

    private String processDesc;

    private String storageCapacity;

    private Integer riskAssessment;

    private Integer surroundingSensitivePoints;

    private LicensePermit.RiskLevel riskLevel;

    private String recommendConditions;

    private String permitConditions;

    private LicensePermit.PermitStatus status;

    private String permitNo;

    private LocalDateTime expireDate;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<ApprovalRecord> approvalRecords;
}
