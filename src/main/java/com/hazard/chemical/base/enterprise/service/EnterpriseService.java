package com.hazard.chemical.base.enterprise.service;

import com.hazard.chemical.entity.Enterprise;
import com.hazard.chemical.entity.Enterprise.EnterpriseType;

import java.util.List;

public interface EnterpriseService {

    Enterprise createEnterprise(Enterprise enterprise);

    Enterprise updateEnterprise(Long id, Enterprise enterprise);

    Enterprise getEnterpriseById(Long id);

    List<Enterprise> listAll();

    List<Enterprise> listByType(EnterpriseType type);

    void deleteEnterprise(Long id);

    void updateQualifyCertificate(Long id, String certificateUrl);
}
