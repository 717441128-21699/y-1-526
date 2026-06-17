package com.hazard.chemical.permit.dto;

import com.hazard.chemical.entity.ApprovalRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentTodoVO {

    private ApprovalRecord.Department department;

    private String departmentName;

    private Long pendingCount;

    private Long urgedCount;

    private Long overdueCount;
}
