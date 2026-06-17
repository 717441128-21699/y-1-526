package com.hazard.chemical.usage.service;

import com.hazard.chemical.entity.ChemicalUsage;
import com.hazard.chemical.entity.ChemicalUsage.UsageStatus;
import com.hazard.chemical.usage.dto.ChemicalUsageVO;
import com.hazard.chemical.usage.dto.UsageApplyDTO;
import com.hazard.chemical.usage.dto.UsageApprovalDTO;

import java.util.List;

public interface UsageService {

    ChemicalUsageVO applyUsage(UsageApplyDTO dto);

    List<ChemicalUsage> listByEnterprise(Long enterpriseId);

    List<ChemicalUsage> listByStatus(UsageStatus status);

    ChemicalUsageVO getById(Long id);

    ChemicalUsageVO approveUsage(UsageApprovalDTO dto);
}
