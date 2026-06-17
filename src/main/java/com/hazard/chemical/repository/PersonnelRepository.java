package com.hazard.chemical.repository;

import com.hazard.chemical.entity.Personnel;
import com.hazard.chemical.entity.Personnel.PersonnelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PersonnelRepository extends JpaRepository<Personnel, Long> {

    List<Personnel> findByEnterpriseId(Long enterpriseId);

    List<Personnel> findByType(PersonnelType type);

    Personnel findByIdCard(String idCard);

    @Query("SELECT p FROM Personnel p WHERE p.licenseExpireDate IS NOT NULL AND p.licenseExpireDate BETWEEN :start AND :end")
    List<Personnel> findByLicenseExpireDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
