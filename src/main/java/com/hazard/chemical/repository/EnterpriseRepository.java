package com.hazard.chemical.repository;

import com.hazard.chemical.entity.Enterprise;
import com.hazard.chemical.entity.Enterprise.EnterpriseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnterpriseRepository extends JpaRepository<Enterprise, Long> {

    List<Enterprise> findByType(EnterpriseType type);

    Enterprise findByCreditCode(String creditCode);

    Optional<Enterprise> findByName(String name);
}
