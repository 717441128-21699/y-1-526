package com.hazard.chemical.permit.dto;

import com.hazard.chemical.entity.ApprovalRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrgeRecordVO {

    private Long id;

    private Long permitId;

    private ApprovalRecord.Department department;

    private String departmentName;

    private Integer urgeCount;

    private LocalDateTime lastUrgeTime;

    private ApprovalRecord.ApprovalStatus status;

    private String statusName;
}
