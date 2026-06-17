package com.hazard.chemical.disposal.service;

import com.hazard.chemical.disposal.dto.WasteApplyDTO;
import com.hazard.chemical.disposal.dto.WasteDisposalVO;
import com.hazard.chemical.entity.WasteDisposal;
import com.hazard.chemical.entity.WasteDisposal.DisposalStatus;

import java.util.List;

public interface DisposalService {

    WasteDisposalVO applyDisposal(WasteApplyDTO dto);

    WasteDisposalVO matchQualifiedEnterprise(Long disposalId);

    WasteDisposalVO startTransfer(Long disposalId);

    WasteDisposalVO completeDisposal(Long disposalId);

    List<WasteDisposal> listByEnterprise(Long enterpriseId);

    List<WasteDisposal> listByDisposalEnterprise(Long disposalEnterpriseId);

    List<WasteDisposal> listByStatus(DisposalStatus status);

    WasteDisposalVO getById(Long id);
}
