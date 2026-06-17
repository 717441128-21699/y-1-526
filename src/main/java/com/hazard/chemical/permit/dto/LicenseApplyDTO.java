package com.hazard.chemical.permit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LicenseApplyDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @NotNull(message = "化学品名称不能为空")
    private String chemicalName;

    @NotNull(message = "化学品类型不能为空")
    private String chemicalType;

    @NotNull(message = "生产规模不能为空")
    private String productionScale;

    @NotNull(message = "工艺描述不能为空")
    private String processDesc;

    @NotNull(message = "储存容量不能为空")
    private String storageCapacity;

    @NotNull(message = "风险评估分数不能为空")
    private Integer riskAssessment;

    @NotNull(message = "周边敏感点分数不能为空")
    private Integer surroundingSensitivePoints;
}
