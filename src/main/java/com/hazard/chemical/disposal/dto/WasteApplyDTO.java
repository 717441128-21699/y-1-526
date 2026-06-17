package com.hazard.chemical.disposal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WasteApplyDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @NotNull(message = "化学品名称不能为空")
    private String chemicalName;

    @NotNull(message = "废弃物类型不能为空")
    private String wasteType;

    @NotNull(message = "废弃物数量不能为空")
    private Double wasteQuantity;
}
