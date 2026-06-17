package com.hazard.chemical.repository;

import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.ApprovalRecord.ApprovalStatus;
import com.hazard.chemical.entity.ApprovalRecord.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApprovalRecordRepository extends JpaRepository<ApprovalRecord, Long> {

    List<ApprovalRecord> findByPermitId(Long permitId);

    List<ApprovalRecord> findByDepartmentAndStatus(Department department, ApprovalStatus status);

    ApprovalRecord findByPermitIdAndDepartment(Long permitId, Department department);

    List<ApprovalRecord> findByDepartmentAndStatusIn(Department department, List<ApprovalStatus> statuses);

    long countByDepartmentAndStatusIn(Department department, List<ApprovalStatus> statuses);

    List<ApprovalRecord> findByDepartmentAndStatusOrderByCreateTimeDesc(Department dept, ApprovalStatus status);

    long countByDepartmentAndStatusAndCreateTimeBefore(Department department, ApprovalStatus status, LocalDateTime createTime);
}
