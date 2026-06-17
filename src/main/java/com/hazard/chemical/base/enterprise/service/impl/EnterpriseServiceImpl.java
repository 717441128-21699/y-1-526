package com.hazard.chemical.base.enterprise.service.impl;

import com.hazard.chemical.base.enterprise.service.EnterpriseService;
import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.entity.Enterprise;
import com.hazard.chemical.entity.Enterprise.EnterpriseType;
import com.hazard.chemical.repository.EnterpriseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnterpriseServiceImpl implements EnterpriseService {

    private final EnterpriseRepository enterpriseRepository;

    @Override
    @Transactional
    public Enterprise createEnterprise(Enterprise enterprise) {
        Enterprise existing = enterpriseRepository.findByCreditCode(enterprise.getCreditCode());
        if (existing != null) {
            throw new BusinessException("统一社会信用代码已存在");
        }
        if (enterprise.getStatus() == null) {
            enterprise.setStatus(0);
        }
        return enterpriseRepository.save(enterprise);
    }

    @Override
    @Transactional
    public Enterprise updateEnterprise(Long id, Enterprise enterprise) {
        Enterprise existing = enterpriseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("企业不存在"));

        if (enterprise.getCreditCode() != null && !enterprise.getCreditCode().equals(existing.getCreditCode())) {
            Enterprise byCreditCode = enterpriseRepository.findByCreditCode(enterprise.getCreditCode());
            if (byCreditCode != null && !byCreditCode.getId().equals(id)) {
                throw new BusinessException("统一社会信用代码已存在");
            }
            existing.setCreditCode(enterprise.getCreditCode());
        }

        if (enterprise.getName() != null) {
            existing.setName(enterprise.getName());
        }
        if (enterprise.getType() != null) {
            existing.setType(enterprise.getType());
        }
        if (enterprise.getLegalPerson() != null) {
            existing.setLegalPerson(enterprise.getLegalPerson());
        }
        if (enterprise.getPhone() != null) {
            existing.setPhone(enterprise.getPhone());
        }
        if (enterprise.getAddress() != null) {
            existing.setAddress(enterprise.getAddress());
        }
        if (enterprise.getLongitude() != null) {
            existing.setLongitude(enterprise.getLongitude());
        }
        if (enterprise.getLatitude() != null) {
            existing.setLatitude(enterprise.getLatitude());
        }
        if (enterprise.getBusinessLicense() != null) {
            existing.setBusinessLicense(enterprise.getBusinessLicense());
        }
        if (enterprise.getStatus() != null) {
            existing.setStatus(enterprise.getStatus());
        }
        if (enterprise.getQualifyCertificate() != null) {
            existing.setQualifyCertificate(enterprise.getQualifyCertificate());
        }

        return enterpriseRepository.save(existing);
    }

    @Override
    public Enterprise getEnterpriseById(Long id) {
        return enterpriseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("企业不存在"));
    }

    @Override
    public List<Enterprise> listAll() {
        return enterpriseRepository.findAll();
    }

    @Override
    public List<Enterprise> listByType(EnterpriseType type) {
        return enterpriseRepository.findByType(type);
    }

    @Override
    @Transactional
    public void deleteEnterprise(Long id) {
        Enterprise existing = enterpriseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("企业不存在"));
        existing.setStatus(1);
        enterpriseRepository.save(existing);
    }

    @Override
    @Transactional
    public void updateQualifyCertificate(Long id, String certificateUrl) {
        Enterprise existing = enterpriseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("企业不存在"));
        existing.setQualifyCertificate(certificateUrl);
        enterpriseRepository.save(existing);
    }
}
