package com.hazard.chemical.repository;

import com.hazard.chemical.entity.WasteDisposal;
import com.hazard.chemical.entity.WasteDisposal.DisposalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WasteDisposalRepository extends JpaRepository<WasteDisposal, Long> {

    List<WasteDisposal> findByEnterpriseId(Long enterpriseId);

    List<WasteDisposal> findByDisposalEnterpriseId(Long disposalEnterpriseId);

    List<WasteDisposal> findByStatus(DisposalStatus status);

    WasteDisposal findByDisposalNo(String disposalNo);

    WasteDisposal findByTransferNo(String transferNo);

    Long countByStatus(DisposalStatus status);
}
