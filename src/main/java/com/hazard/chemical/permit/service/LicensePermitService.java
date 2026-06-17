package com.hazard.chemical.permit.service;

import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.LicensePermit;
import com.hazard.chemical.permit.dto.LicenseApplyDTO;
import com.hazard.chemical.permit.dto.LicenseApprovalDTO;
import com.hazard.chemical.permit.dto.LicensePermitVO;

import java.util.List;

public interface LicensePermitService {

    LicensePermitVO applyLicense(LicenseApplyDTO dto);

    LicensePermitVO getPermitById(Long id);

    List<LicensePermit> listByEnterprise(Long enterpriseId);

    List<LicensePermit> listByStatus(LicensePermit.PermitStatus status);

    LicensePermitVO approveLicense(LicenseApprovalDTO dto);

    void urgeApproval(Long permitId, ApprovalRecord.Department department);
}
