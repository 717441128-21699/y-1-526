package com.hazard.chemical.usage.service.impl;

import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.entity.ChemicalUsage;
import com.hazard.chemical.entity.ChemicalUsage.UsageStatus;
import com.hazard.chemical.repository.ChemicalUsageRepository;
import com.hazard.chemical.usage.dto.ChemicalUsageVO;
import com.hazard.chemical.usage.dto.UsageApplyDTO;
import com.hazard.chemical.usage.dto.UsageApprovalDTO;
import com.hazard.chemical.usage.service.UsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsageServiceImpl implements UsageService {

    private final ChemicalUsageRepository chemicalUsageRepository;

    @Override
    @Transactional
    public ChemicalUsageVO applyUsage(UsageApplyDTO dto) {
        Double historicalAvgUsage = calculateHistoricalAvg(dto.getEnterpriseId(), dto.getChemicalName());
        if (historicalAvgUsage == null) {
            historicalAvgUsage = dto.getApplyAmount() * 0.8;
        }

        UsageStatus status = UsageStatus.APPROVED;
        StringBuilder riskReason = new StringBuilder();

        if (dto.getApplyAmount() > historicalAvgUsage * 1.5) {
            status = UsageStatus.EXCESS_WARNING;
            riskReason.append("申请量超过历史平均用量150%");
        }

        if (dto.getCurrentStock() < dto.getApplyAmount() * 0.1) {
            status = UsageStatus.EXCESS_WARNING;
            if (riskReason.length() > 0) {
                riskReason.append("；");
            }
            riskReason.append("库存低于申请量10%");
        }

        ChemicalUsage usage = ChemicalUsage.builder()
                .enterpriseId(dto.getEnterpriseId())
                .chemicalName(dto.getChemicalName())
                .applyAmount(dto.getApplyAmount())
                .historicalAvgUsage(historicalAvgUsage)
                .currentStock(dto.getCurrentStock())
                .riskReason(riskReason.length() > 0 ? riskReason.toString() : null)
                .status(status)
                .build();

        usage = chemicalUsageRepository.save(usage);
        return buildVO(usage);
    }

    private Double calculateHistoricalAvg(Long enterpriseId, String chemicalName) {
        List<ChemicalUsage> recentRecords = chemicalUsageRepository
                .findByEnterpriseIdAndChemicalNameAndStatusOrderByCreateTimeDesc(
                        enterpriseId, chemicalName, UsageStatus.APPROVED, PageRequest.of(0, 10));

        if (recentRecords.isEmpty()) {
            return null;
        }

        double sum = 0;
        for (ChemicalUsage record : recentRecords) {
            if (record.getApplyAmount() != null) {
                sum += record.getApplyAmount();
            }
        }
        return sum / recentRecords.size();
    }

    @Override
    public List<ChemicalUsage> listByEnterprise(Long enterpriseId) {
        return chemicalUsageRepository.findByEnterpriseId(enterpriseId);
    }

    @Override
    public List<ChemicalUsage> listByStatus(UsageStatus status) {
        return chemicalUsageRepository.findByStatus(status);
    }

    @Override
    public ChemicalUsageVO getById(Long id) {
        ChemicalUsage usage = chemicalUsageRepository.findById(id)
                .orElseThrow(() -> new BusinessException("领用记录不存在"));
        return buildVO(usage);
    }

    @Override
    @Transactional
    public ChemicalUsageVO approveUsage(UsageApprovalDTO dto) {
        ChemicalUsage usage = chemicalUsageRepository.findById(dto.getUsageId())
                .orElseThrow(() -> new BusinessException("领用记录不存在"));

        if (usage.getStatus() != UsageStatus.EXCESS_WARNING) {
            throw new BusinessException("当前状态不允许审批");
        }

        usage.setApproverId(dto.getApproverId());
        usage.setApproverName(dto.getApproverName());
        usage.setApproveTime(LocalDateTime.now());
        usage.setStatus(dto.getApproved() ? UsageStatus.APPROVED : UsageStatus.REJECTED);

        usage = chemicalUsageRepository.save(usage);
        return buildVO(usage);
    }

    private ChemicalUsageVO buildVO(ChemicalUsage usage) {
        return ChemicalUsageVO.builder()
                .id(usage.getId())
                .enterpriseId(usage.getEnterpriseId())
                .chemicalName(usage.getChemicalName())
                .applyAmount(usage.getApplyAmount())
                .historicalAvgUsage(usage.getHistoricalAvgUsage())
                .currentStock(usage.getCurrentStock())
                .riskReason(usage.getRiskReason())
                .status(usage.getStatus())
                .approverId(usage.getApproverId())
                .approverName(usage.getApproverName())
                .approveTime(usage.getApproveTime())
                .createTime(usage.getCreateTime())
                .build();
    }
}
