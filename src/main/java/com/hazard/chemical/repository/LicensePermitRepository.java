package com.hazard.chemical.repository;

import com.hazard.chemical.entity.LicensePermit;
import com.hazard.chemical.entity.LicensePermit.PermitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LicensePermitRepository extends JpaRepository<LicensePermit, Long> {

    List<LicensePermit> findByEnterpriseId(Long enterpriseId);

    List<LicensePermit> findByStatus(PermitStatus status);

    LicensePermit findByApplyNo(String applyNo);

    LicensePermit findByPermitNo(String permitNo);

    Long countByStatus(PermitStatus status);
}
