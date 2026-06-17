package com.hazard.chemical.repository;

import com.hazard.chemical.entity.DailyReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DailyReportRepository extends JpaRepository<DailyReport, Long> {

    @Query("SELECT d FROM DailyReport d WHERE d.reportDate >= :start AND d.reportDate <= :end ORDER BY d.reportDate DESC")
    List<DailyReport> findByReportDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<DailyReport> findByRegion(String region);

    DailyReport findByReportDateAndRegion(LocalDateTime reportDate, String region);
}
