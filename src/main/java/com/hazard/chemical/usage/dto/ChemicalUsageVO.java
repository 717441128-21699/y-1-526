package com.hazard.chemical.usage.dto;

import com.hazard.chemical.entity.ChemicalUsage.UsageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChemicalUsageVO {

    private Long id;

    private Long enterpriseId;

    private String chemicalName;

    private Double applyAmount;

    private Double historicalAvgUsage;

    private Double currentStock;

    private String riskReason;

    private UsageStatus status;

    private Long approverId;

    private String approverName;

    private LocalDateTime approveTime;

    private LocalDateTime createTime;
}
