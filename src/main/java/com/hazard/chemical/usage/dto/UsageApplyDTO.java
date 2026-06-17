package com.hazard.chemical.usage.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UsageApplyDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @NotNull(message = "化学品名称不能为空")
    private String chemicalName;

    @NotNull(message = "申请数量不能为空")
    private Double applyAmount;

    @NotNull(message = "当前库存不能为空")
    private Double currentStock;
}
