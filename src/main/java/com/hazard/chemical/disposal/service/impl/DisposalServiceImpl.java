package com.hazard.chemical.disposal.service.impl;

import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.disposal.dto.WasteApplyDTO;
import com.hazard.chemical.disposal.dto.WasteDisposalVO;
import com.hazard.chemical.disposal.service.DisposalService;
import com.hazard.chemical.entity.Enterprise;
import com.hazard.chemical.entity.Enterprise.EnterpriseType;
import com.hazard.chemical.entity.WasteDisposal;
import com.hazard.chemical.entity.WasteDisposal.DisposalStatus;
import com.hazard.chemical.repository.EnterpriseRepository;
import com.hazard.chemical.repository.WasteDisposalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisposalServiceImpl implements DisposalService {

    private final WasteDisposalRepository wasteDisposalRepository;
    private final EnterpriseRepository enterpriseRepository;

    @Override
    @Transactional
    public WasteDisposalVO applyDisposal(WasteApplyDTO dto) {
        String disposalNo = "FZ" + System.currentTimeMillis();

        WasteDisposal disposal = WasteDisposal.builder()
                .enterpriseId(dto.getEnterpriseId())
                .disposalNo(disposalNo)
                .chemicalName(dto.getChemicalName())
                .wasteType(dto.getWasteType())
                .wasteQuantity(dto.getWasteQuantity())
                .status(DisposalStatus.PENDING)
                .build();

        disposal = wasteDisposalRepository.save(disposal);
        return buildVO(disposal);
    }

    @Override
    @Transactional
    public WasteDisposalVO matchQualifiedEnterprise(Long disposalId) {
        WasteDisposal disposal = wasteDisposalRepository.findById(disposalId)
                .orElseThrow(() -> new BusinessException("废弃处置记录不存在"));

        if (disposal.getStatus() != DisposalStatus.PENDING) {
            throw new BusinessException("当前状态不允许匹配处置单位");
        }

        List<Enterprise> disposalEnterprises = enterpriseRepository.findByType(EnterpriseType.DISPOSAL);
        if (disposalEnterprises.isEmpty()) {
            throw new BusinessException("未找到符合条件的处置企业");
        }

        Enterprise matchedEnterprise = disposalEnterprises.get(0);

        disposal.setDisposalEnterpriseId(matchedEnterprise.getId());
        disposal.setStatus(DisposalStatus.MATCHED);
        disposal.setMatchedTime(LocalDateTime.now());
        disposal.setTransferNo("ZY" + System.currentTimeMillis());

        disposal = wasteDisposalRepository.save(disposal);
        return buildVO(disposal);
    }

    @Override
    @Transactional
    public WasteDisposalVO startTransfer(Long disposalId) {
        WasteDisposal disposal = wasteDisposalRepository.findById(disposalId)
                .orElseThrow(() -> new BusinessException("废弃处置记录不存在"));

        if (disposal.getStatus() != DisposalStatus.MATCHED) {
            throw new BusinessException("当前状态不允许开始转移");
        }

        disposal.setStatus(DisposalStatus.IN_TRANSIT);
        disposal.setTransferTime(LocalDateTime.now());

        disposal = wasteDisposalRepository.save(disposal);
        return buildVO(disposal);
    }

    @Override
    @Transactional
    public WasteDisposalVO completeDisposal(Long disposalId) {
        WasteDisposal disposal = wasteDisposalRepository.findById(disposalId)
                .orElseThrow(() -> new BusinessException("废弃处置记录不存在"));

        if (disposal.getStatus() != DisposalStatus.IN_TRANSIT) {
            throw new BusinessException("当前状态不允许完成处置");
        }

        disposal.setStatus(DisposalStatus.DISPOSED);
        disposal.setDisposalTime(LocalDateTime.now());

        disposal = wasteDisposalRepository.save(disposal);
        return buildVO(disposal);
    }

    @Override
    public List<WasteDisposal> listByEnterprise(Long enterpriseId) {
        return wasteDisposalRepository.findByEnterpriseId(enterpriseId);
    }

    @Override
    public List<WasteDisposal> listByDisposalEnterprise(Long disposalEnterpriseId) {
        return wasteDisposalRepository.findByDisposalEnterpriseId(disposalEnterpriseId);
    }

    @Override
    public List<WasteDisposal> listByStatus(DisposalStatus status) {
        return wasteDisposalRepository.findByStatus(status);
    }

    @Override
    public WasteDisposalVO getById(Long id) {
        WasteDisposal disposal = wasteDisposalRepository.findById(id)
                .orElseThrow(() -> new BusinessException("废弃处置记录不存在"));
        return buildVO(disposal);
    }

    private WasteDisposalVO buildVO(WasteDisposal disposal) {
        String disposalEnterpriseName = null;
        if (disposal.getDisposalEnterpriseId() != null) {
            disposalEnterpriseName = enterpriseRepository.findById(disposal.getDisposalEnterpriseId())
                    .map(Enterprise::getName)
                    .orElse(null);
        }

        return WasteDisposalVO.builder()
                .id(disposal.getId())
                .enterpriseId(disposal.getEnterpriseId())
                .disposalNo(disposal.getDisposalNo())
                .chemicalName(disposal.getChemicalName())
                .wasteType(disposal.getWasteType())
                .wasteQuantity(disposal.getWasteQuantity())
                .disposalEnterpriseId(disposal.getDisposalEnterpriseId())
                .disposalEnterpriseName(disposalEnterpriseName)
                .transferNo(disposal.getTransferNo())
                .status(disposal.getStatus())
                .matchedTime(disposal.getMatchedTime())
                .transferTime(disposal.getTransferTime())
                .disposalTime(disposal.getDisposalTime())
                .createTime(disposal.getCreateTime())
                .build();
    }
}
