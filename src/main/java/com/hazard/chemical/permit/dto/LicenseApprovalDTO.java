package com.hazard.chemical.permit.dto;

import com.hazard.chemical.entity.ApprovalRecord;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LicenseApprovalDTO {

    @NotNull(message = "许可ID不能为空")
    private Long permitId;

    @NotNull(message = "审批部门不能为空")
    private ApprovalRecord.Department department;

    @NotNull(message = "审批人ID不能为空")
    private Long approverId;

    @NotNull(message = "审批人姓名不能为空")
    private String approverName;

    private String opinion;

    @NotNull(message = "审批结果不能为空")
    private Boolean approved;
}
