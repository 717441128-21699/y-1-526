package com.hazard.chemical.disposal.dto;

import com.hazard.chemical.entity.WasteDisposal.DisposalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WasteDisposalVO {

    private Long id;

    private Long enterpriseId;

    private String disposalNo;

    private String chemicalName;

    private String wasteType;

    private Double wasteQuantity;

    private Long disposalEnterpriseId;

    private String disposalEnterpriseName;

    private String transferNo;

    private DisposalStatus status;

    private LocalDateTime matchedTime;

    private LocalDateTime transferTime;

    private LocalDateTime disposalTime;

    private LocalDateTime createTime;
}
