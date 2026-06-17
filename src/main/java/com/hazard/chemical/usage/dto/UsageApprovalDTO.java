package com.hazard.chemical.usage.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UsageApprovalDTO {

    @NotNull(message = "领用记录ID不能为空")
    private Long usageId;

    @NotNull(message = "审批人ID不能为空")
    private Long approverId;

    @NotNull(message = "审批人姓名不能为空")
    private String approverName;

    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    private String opinion;
}
