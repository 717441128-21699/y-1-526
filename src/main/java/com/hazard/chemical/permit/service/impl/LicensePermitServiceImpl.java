package com.hazard.chemical.permit.service.impl;

import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.Enterprise;
import com.hazard.chemical.entity.LicensePermit;
import com.hazard.chemical.permit.dto.ApprovalRecordVO;
import com.hazard.chemical.permit.dto.DepartmentTodoVO;
import com.hazard.chemical.permit.dto.LicenseApplyDTO;
import com.hazard.chemical.permit.dto.LicenseApprovalDTO;
import com.hazard.chemical.permit.dto.LicensePermitVO;
import com.hazard.chemical.permit.dto.UrgeRecordVO;
import com.hazard.chemical.permit.service.LicensePermitService;
import com.hazard.chemical.repository.ApprovalRecordRepository;
import com.hazard.chemical.repository.EnterpriseRepository;
import com.hazard.chemical.repository.LicensePermitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LicensePermitServiceImpl implements LicensePermitService {

    private final LicensePermitRepository licensePermitRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final EnterpriseRepository enterpriseRepository;

    @Override
    @Transactional
    public LicensePermitVO applyLicense(LicenseApplyDTO dto) {
        LicensePermit.RiskLevel riskLevel = calculateRiskLevel(dto.getRiskAssessment(), dto.getSurroundingSensitivePoints());
        String recommendConditions = generateRecommendConditions(riskLevel);
        String applyNo = "XK" + System.currentTimeMillis();

        LicensePermit permit = LicensePermit.builder()
                .enterpriseId(dto.getEnterpriseId())
                .applyNo(applyNo)
                .chemicalName(dto.getChemicalName())
                .chemicalType(dto.getChemicalType())
                .productionScale(dto.getProductionScale())
                .processDesc(dto.getProcessDesc())
                .storageCapacity(dto.getStorageCapacity())
                .riskAssessment(dto.getRiskAssessment())
                .surroundingSensitivePoints(dto.getSurroundingSensitivePoints())
                .riskLevel(riskLevel)
                .recommendConditions(recommendConditions)
                .status(LicensePermit.PermitStatus.PENDING)
                .build();
        permit = licensePermitRepository.save(permit);

        List<ApprovalRecord.Department> departments = Arrays.asList(
                ApprovalRecord.Department.SAFETY_SUPERVISOR,
                ApprovalRecord.Department.ENVIRONMENTAL,
                ApprovalRecord.Department.FIRE_FIGHTING
        );
        for (ApprovalRecord.Department dept : departments) {
            ApprovalRecord record = ApprovalRecord.builder()
                    .permitId(permit.getId())
                    .department(dept)
                    .status(ApprovalRecord.ApprovalStatus.PENDING)
                    .urgeCount(0)
                    .build();
            approvalRecordRepository.save(record);
        }

        return buildPermitVO(permit);
    }

    private LicensePermit.RiskLevel calculateRiskLevel(int riskAssessment, int sensitivePoints) {
        double score = riskAssessment * 0.6 + sensitivePoints * 0.4;
        if (score < 30) {
            return LicensePermit.RiskLevel.LOW;
        } else if (score < 60) {
            return LicensePermit.RiskLevel.MEDIUM;
        } else if (score < 80) {
            return LicensePermit.RiskLevel.HIGH;
        } else {
            return LicensePermit.RiskLevel.EXTREME;
        }
    }

    private String generateRecommendConditions(LicensePermit.RiskLevel level) {
        return switch (level) {
            case LOW -> "1. 建立基本安全生产管理制度；2. 配备基础消防器材；3. 定期进行安全培训";
            case MEDIUM -> "1. 建立完善安全生产管理制度；2. 配备专业消防设备和应急物资；3. 每季度进行安全演练；4. 设置专职安全管理人员；5. 安装视频监控系统";
            case HIGH -> "1. 建立严格安全生产管理制度和应急预案；2. 配备自动化安全监测系统；3. 每月进行安全演练；4. 设置安全管理部门；5. 安装气体检测和报警装置；6. 建立危险化学品出入库台账；7. 与周边单位建立应急联动机制";
            case EXTREME -> "1. 建立最严格的安全生产管理制度和多级应急预案；2. 配备智能化安全监测和预警系统；3. 每周进行安全检查，每月进行综合演练；4. 设置独立安全管理机构；5. 安装全方位气体检测、视频监控和自动喷淋系统；6. 建立危险化学品全生命周期管理系统；7. 与政府应急部门建立实时联动机制；8. 配备专业应急救援队伍和装备；9. 设置安全缓冲距离和防护屏障";
        };
    }

    @Override
    public LicensePermitVO getPermitById(Long id) {
        LicensePermit permit = licensePermitRepository.findById(id)
                .orElseThrow(() -> new BusinessException("许可申请不存在"));
        return buildPermitVO(permit);
    }

    @Override
    public List<LicensePermitVO> listByEnterprise(Long enterpriseId) {
        List<LicensePermit> permits = licensePermitRepository.findByEnterpriseId(enterpriseId);
        return permits.stream()
                .map(this::buildPermitVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<LicensePermitVO> listByStatus(LicensePermit.PermitStatus status) {
        List<LicensePermit> permits = licensePermitRepository.findByStatus(status);
        return permits.stream()
                .map(this::buildPermitVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public LicensePermitVO approveLicense(LicenseApprovalDTO dto) {
        LicensePermit permit = licensePermitRepository.findById(dto.getPermitId())
                .orElseThrow(() -> new BusinessException("许可申请不存在"));

        if (permit.getStatus() != LicensePermit.PermitStatus.PENDING) {
            throw new BusinessException("当前申请状态不允许审批");
        }

        ApprovalRecord record = approvalRecordRepository.findByPermitIdAndDepartment(dto.getPermitId(), dto.getDepartment());
        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }
        if (record.getStatus() == ApprovalRecord.ApprovalStatus.APPROVED || record.getStatus() == ApprovalRecord.ApprovalStatus.REJECTED) {
            throw new BusinessException("该部门已完成审批，不可重复审批");
        }

        record.setApproverId(dto.getApproverId());
        record.setApproverName(dto.getApproverName());
        record.setOpinion(dto.getOpinion());
        record.setApproveTime(LocalDateTime.now());
        record.setStatus(dto.getApproved() ? ApprovalRecord.ApprovalStatus.APPROVED : ApprovalRecord.ApprovalStatus.REJECTED);
        approvalRecordRepository.save(record);

        List<ApprovalRecord> allRecords = approvalRecordRepository.findByPermitId(dto.getPermitId());
        boolean hasRejected = allRecords.stream().anyMatch(r -> r.getStatus() == ApprovalRecord.ApprovalStatus.REJECTED);
        boolean allApproved = allRecords.stream().allMatch(r -> r.getStatus() == ApprovalRecord.ApprovalStatus.APPROVED);

        if (hasRejected) {
            permit.setStatus(LicensePermit.PermitStatus.REJECTED);
        } else if (allApproved) {
            permit.setStatus(LicensePermit.PermitStatus.APPROVED);
            permit.setPermitNo("XKZ" + System.currentTimeMillis());
            permit.setExpireDate(LocalDateTime.now().plusYears(3));
            permit.setPermitConditions(permit.getRecommendConditions());
        }

        permit = licensePermitRepository.save(permit);
        return buildPermitVO(permit);
    }

    @Override
    @Transactional
    public void urgeApproval(Long permitId, ApprovalRecord.Department department) {
        LicensePermit permit = licensePermitRepository.findById(permitId)
                .orElseThrow(() -> new BusinessException("许可申请不存在"));

        if (permit.getStatus() != LicensePermit.PermitStatus.PENDING) {
            throw new BusinessException("当前申请状态不允许催办");
        }

        ApprovalRecord record = approvalRecordRepository.findByPermitIdAndDepartment(permitId, department);
        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }
        if (record.getStatus() == ApprovalRecord.ApprovalStatus.APPROVED || record.getStatus() == ApprovalRecord.ApprovalStatus.REJECTED) {
            throw new BusinessException("该部门已完成审批，不可催办");
        }

        record.setUrgeCount(record.getUrgeCount() == null ? 1 : record.getUrgeCount() + 1);
        record.setStatus(ApprovalRecord.ApprovalStatus.URGED);
        approvalRecordRepository.save(record);
    }

    @Override
    public List<ApprovalRecordVO> listTodoByDepartment(ApprovalRecord.Department department) {
        List<ApprovalRecord.ApprovalStatus> statuses = Arrays.asList(
                ApprovalRecord.ApprovalStatus.PENDING,
                ApprovalRecord.ApprovalStatus.URGED
        );
        List<ApprovalRecord> records = approvalRecordRepository.findByDepartmentAndStatusIn(department, statuses);
        return records.stream()
                .sorted((r1, r2) -> r1.getCreateTime().compareTo(r2.getCreateTime()))
                .map(this::buildApprovalRecordVO)
                .collect(Collectors.toList());
    }

    @Override
    public DepartmentTodoVO getDepartmentTodoStats(ApprovalRecord.Department department) {
        long pendingCount = approvalRecordRepository.countByDepartmentAndStatusIn(
                department,
                Arrays.asList(ApprovalRecord.ApprovalStatus.PENDING)
        );
        long urgedCount = approvalRecordRepository.countByDepartmentAndStatusIn(
                department,
                Arrays.asList(ApprovalRecord.ApprovalStatus.URGED)
        );
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);
        long overdueCount = approvalRecordRepository.countByDepartmentAndStatusAndCreateTimeBefore(
                department,
                ApprovalRecord.ApprovalStatus.PENDING,
                twoHoursAgo
        );
        overdueCount += approvalRecordRepository.countByDepartmentAndStatusAndCreateTimeBefore(
                department,
                ApprovalRecord.ApprovalStatus.URGED,
                twoHoursAgo
        );

        return DepartmentTodoVO.builder()
                .department(department)
                .departmentName(getDepartmentName(department))
                .pendingCount(pendingCount)
                .urgedCount(urgedCount)
                .overdueCount(overdueCount)
                .build();
    }

    @Override
    public List<UrgeRecordVO> listUrgedRecords(ApprovalRecord.Department department) {
        List<ApprovalRecord> records = approvalRecordRepository.findByDepartmentAndStatusOrderByCreateTimeDesc(
                department,
                ApprovalRecord.ApprovalStatus.URGED
        );
        return records.stream()
                .map(this::buildUrgeRecordVO)
                .collect(Collectors.toList());
    }

    @Override
    public LicensePermitVO getPermitDetailByNo(String permitNo) {
        LicensePermit permit = licensePermitRepository.findByPermitNo(permitNo);
        if (permit == null) {
            throw new BusinessException("许可证不存在");
        }
        return buildPermitVO(permit);
    }

    private LicensePermitVO buildPermitVO(LicensePermit permit) {
        List<ApprovalRecord> approvalRecords = approvalRecordRepository.findByPermitId(permit.getId());
        List<ApprovalRecordVO> approvalRecordVOs = approvalRecords.stream()
                .map(this::buildApprovalRecordVO)
                .collect(Collectors.toList());

        String enterpriseName = null;
        if (permit.getEnterpriseId() != null) {
            Enterprise enterprise = enterpriseRepository.findById(permit.getEnterpriseId()).orElse(null);
            if (enterprise != null) {
                enterpriseName = enterprise.getName();
            }
        }

        return LicensePermitVO.builder()
                .id(permit.getId())
                .enterpriseId(permit.getEnterpriseId())
                .enterpriseName(enterpriseName)
                .applyNo(permit.getApplyNo())
                .chemicalName(permit.getChemicalName())
                .chemicalType(permit.getChemicalType())
                .productionScale(permit.getProductionScale())
                .processDesc(permit.getProcessDesc())
                .storageCapacity(permit.getStorageCapacity())
                .riskAssessment(permit.getRiskAssessment())
                .surroundingSensitivePoints(permit.getSurroundingSensitivePoints())
                .riskLevel(permit.getRiskLevel())
                .recommendConditions(permit.getRecommendConditions())
                .permitConditions(permit.getPermitConditions())
                .status(permit.getStatus())
                .permitNo(permit.getPermitNo())
                .expireDate(permit.getExpireDate())
                .createTime(permit.getCreateTime())
                .updateTime(permit.getUpdateTime())
                .approvalRecords(approvalRecordVOs)
                .build();
    }

    private ApprovalRecordVO buildApprovalRecordVO(ApprovalRecord record) {
        return ApprovalRecordVO.builder()
                .id(record.getId())
                .permitId(record.getPermitId())
                .department(record.getDepartment())
                .departmentName(getDepartmentName(record.getDepartment()))
                .approverId(record.getApproverId())
                .approverName(record.getApproverName())
                .opinion(record.getOpinion())
                .status(record.getStatus())
                .statusName(getStatusName(record.getStatus()))
                .approveTime(record.getApproveTime())
                .urgeCount(record.getUrgeCount())
                .createTime(record.getCreateTime())
                .build();
    }

    private UrgeRecordVO buildUrgeRecordVO(ApprovalRecord record) {
        return UrgeRecordVO.builder()
                .id(record.getId())
                .permitId(record.getPermitId())
                .department(record.getDepartment())
                .departmentName(getDepartmentName(record.getDepartment()))
                .urgeCount(record.getUrgeCount())
                .lastUrgeTime(record.getCreateTime())
                .status(record.getStatus())
                .statusName(getStatusName(record.getStatus()))
                .build();
    }

    private String getDepartmentName(ApprovalRecord.Department department) {
        if (department == null) {
            return null;
        }
        return switch (department) {
            case SAFETY_SUPERVISOR -> "安全生产监督管理局";
            case ENVIRONMENTAL -> "生态环境局";
            case FIRE_FIGHTING -> "消防救援支队";
        };
    }

    private String getStatusName(ApprovalRecord.ApprovalStatus status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case PENDING -> "待审批";
            case APPROVED -> "已通过";
            case REJECTED -> "已拒绝";
            case URGED -> "已催办";
        };
    }
}
