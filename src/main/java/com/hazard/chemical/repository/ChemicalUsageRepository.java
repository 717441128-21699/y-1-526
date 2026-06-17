package com.hazard.chemical.repository;

import com.hazard.chemical.entity.ChemicalUsage;
import com.hazard.chemical.entity.ChemicalUsage.UsageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChemicalUsageRepository extends JpaRepository<ChemicalUsage, Long> {

    List<ChemicalUsage> findByEnterpriseId(Long enterpriseId);

    List<ChemicalUsage> findByStatus(UsageStatus status);

    Long countByStatus(UsageStatus status);

    List<ChemicalUsage> findByEnterpriseIdAndChemicalNameAndStatusOrderByCreateTimeDesc(
            Long enterpriseId, String chemicalName, UsageStatus status, Pageable pageable);
}
