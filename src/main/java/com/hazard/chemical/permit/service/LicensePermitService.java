package com.hazard.chemical.permit.service;

import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.LicensePermit;
import com.hazard.chemical.permit.dto.ApprovalRecordVO;
import com.hazard.chemical.permit.dto.DepartmentTodoVO;
import com.hazard.chemical.permit.dto.LicenseApplyDTO;
import com.hazard.chemical.permit.dto.LicenseApprovalDTO;
import com.hazard.chemical.permit.dto.LicensePermitVO;
import com.hazard.chemical.permit.dto.UrgeRecordVO;

import java.util.List;

public interface LicensePermitService {

    LicensePermitVO applyLicense(LicenseApplyDTO dto);

    LicensePermitVO getPermitById(Long id);

    List<LicensePermitVO> listByEnterprise(Long enterpriseId);

    List<LicensePermitVO> listByStatus(LicensePermit.PermitStatus status);

    LicensePermitVO approveLicense(LicenseApprovalDTO dto);

    void urgeApproval(Long permitId, ApprovalRecord.Department department);

    List<ApprovalRecordVO> listTodoByDepartment(ApprovalRecord.Department department);

    DepartmentTodoVO getDepartmentTodoStats(ApprovalRecord.Department department);

    List<UrgeRecordVO> listUrgedRecords(ApprovalRecord.Department department);

    LicensePermitVO getPermitDetailByNo(String permitNo);
}
