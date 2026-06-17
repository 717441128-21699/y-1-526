package com.hazard.chemical.analysis.service;

import com.alibaba.excel.EasyExcel;
import com.hazard.chemical.analysis.excel.DailyReportExcelVO;
import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.entity.Alarm.AlarmLevel;
import com.hazard.chemical.entity.Alarm.AlarmStatus;
import com.hazard.chemical.entity.Alarm.AlarmType;
import com.hazard.chemical.entity.ChemicalUsage;
import com.hazard.chemical.entity.ChemicalUsage.UsageStatus;
import com.hazard.chemical.entity.DailyReport;
import com.hazard.chemical.entity.LicensePermit;
import com.hazard.chemical.entity.TransportPlan;
import com.hazard.chemical.entity.WasteDisposal;
import com.hazard.chemical.entity.WasteDisposal.DisposalStatus;
import com.hazard.chemical.repository.AlarmRepository;
import com.hazard.chemical.repository.ChemicalUsageRepository;
import com.hazard.chemical.repository.DailyReportRepository;
import com.hazard.chemical.repository.LicensePermitRepository;
import com.hazard.chemical.repository.TransportPlanRepository;
import com.hazard.chemical.repository.WasteDisposalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final DailyReportRepository dailyReportRepository;
    private final LicensePermitRepository licensePermitRepository;
    private final TransportPlanRepository transportPlanRepository;
    private final AlarmRepository alarmRepository;
    private final ChemicalUsageRepository chemicalUsageRepository;
    private final WasteDisposalRepository wasteDisposalRepository;

    @Transactional
    public DailyReport generateDailyReport(LocalDate reportDate) {
        LocalDateTime startOfDay = reportDate.atStartOfDay();
        LocalDateTime endOfDay = reportDate.atTime(23, 59, 59);

        int productionPermits = countLicensePermitsByCreateTimeBetween(startOfDay, endOfDay);
        int transportPlans = countTransportPlansByCreateTimeBetween(startOfDay, endOfDay);
        int transportAbnormals = countAlarmsByTypeAndCreateTimeBetween(
                List.of(AlarmType.TEMPERATURE_ABNORMAL, AlarmType.PRESSURE_ABNORMAL),
                startOfDay, endOfDay);
        int usageWarnings = countChemicalUsagesByStatusAndCreateTimeBetween(
                UsageStatus.EXCESS_WARNING, startOfDay, endOfDay);
        int disposals = countWasteDisposalsByStatusAndDisposalTimeBetween(
                DisposalStatus.DISPOSED, startOfDay, endOfDay);

        int totalIncidents = countAlarmsByLevelInAndCreateTimeBetween(
                List.of(AlarmLevel.RED, AlarmLevel.ORANGE), startOfDay, endOfDay);

        int avgResponseTime = calculateAvgResponseTime(startOfDay, endOfDay);

        double complianceRate;
        if (transportPlans == 0) {
            complianceRate = 100.0;
        } else {
            complianceRate = (1 - (double) transportAbnormals / transportPlans) * 100;
            complianceRate = Math.max(0, Math.min(100, complianceRate));
        }

        DailyReport report = DailyReport.builder()
                .reportDate(startOfDay)
                .region("全市")
                .totalIncidents(totalIncidents)
                .avgResponseTime(avgResponseTime)
                .complianceRate(complianceRate)
                .productionPermits(productionPermits)
                .transportPlans(transportPlans)
                .transportAbnormals(transportAbnormals)
                .usageWarnings(usageWarnings)
                .disposals(disposals)
                .build();

        return dailyReportRepository.save(report);
    }

    public List<DailyReport> listReports(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        return dailyReportRepository.findByReportDateBetween(start, end);
    }

    public DailyReport getReportById(Long id) {
        return dailyReportRepository.findById(id).orElse(null);
    }

    public String exportReportsToExcel(LocalDate startDate, LocalDate endDate) {
        List<DailyReport> reports = listReports(startDate, endDate);
        List<DailyReportExcelVO> voList = new ArrayList<>();
        for (DailyReport report : reports) {
            DailyReportExcelVO vo = new DailyReportExcelVO();
            vo.setId(report.getId());
            vo.setReportDate(report.getReportDate());
            vo.setRegion(report.getRegion());
            vo.setTotalIncidents(report.getTotalIncidents());
            vo.setAvgResponseTime(report.getAvgResponseTime());
            vo.setComplianceRate(report.getComplianceRate());
            vo.setProductionPermits(report.getProductionPermits());
            vo.setTransportPlans(report.getTransportPlans());
            vo.setTransportAbnormals(report.getTransportAbnormals());
            vo.setUsageWarnings(report.getUsageWarnings());
            vo.setDisposals(report.getDisposals());
            vo.setCreateTime(report.getCreateTime());
            voList.add(vo);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String fileName = "日报统计_" + startDate.format(formatter) + "-" + endDate.format(formatter) + ".xlsx";
        String filePath = "d:/temp/" + fileName;

        EasyExcel.write(filePath, DailyReportExcelVO.class)
                .sheet("日报统计")
                .doWrite(voList);

        log.info("日报导出成功: {}", filePath);
        return filePath;
    }

    public Map<String, Object> getChainStatistics() {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> permitStats = new HashMap<>();
        List<LicensePermit> allPermits = licensePermitRepository.findAll();
        permitStats.put("total", allPermits.size());
        Map<String, Integer> permitStatusMap = new HashMap<>();
        for (LicensePermit.PermitStatus status : LicensePermit.PermitStatus.values()) {
            permitStatusMap.put(status.name(), (int) allPermits.stream()
                    .filter(p -> p.getStatus() == status).count());
        }
        permitStats.put("statusDistribution", permitStatusMap);
        result.put("permit", permitStats);

        Map<String, Object> transportStats = new HashMap<>();
        List<TransportPlan> allTransports = transportPlanRepository.findAll();
        transportStats.put("total", allTransports.size());
        Map<String, Integer> transportStatusMap = new HashMap<>();
        for (TransportPlan.PlanStatus status : TransportPlan.PlanStatus.values()) {
            transportStatusMap.put(status.name(), (int) allTransports.stream()
                    .filter(p -> p.getStatus() == status).count());
        }
        transportStats.put("statusDistribution", transportStatusMap);
        result.put("transport", transportStats);

        Map<String, Object> alarmStats = new HashMap<>();
        List<Alarm> allAlarms = alarmRepository.findAll();
        alarmStats.put("total", allAlarms.size());
        Map<String, Integer> alarmStatusMap = new HashMap<>();
        for (AlarmStatus status : AlarmStatus.values()) {
            alarmStatusMap.put(status.name(), (int) allAlarms.stream()
                    .filter(a -> a.getStatus() == status).count());
        }
        alarmStats.put("statusDistribution", alarmStatusMap);
        Map<String, Integer> alarmLevelMap = new HashMap<>();
        for (AlarmLevel level : AlarmLevel.values()) {
            alarmLevelMap.put(level.name(), (int) allAlarms.stream()
                    .filter(a -> a.getLevel() == level).count());
        }
        alarmStats.put("levelDistribution", alarmLevelMap);
        result.put("alarm", alarmStats);

        Map<String, Object> usageStats = new HashMap<>();
        List<ChemicalUsage> allUsages = chemicalUsageRepository.findAll();
        usageStats.put("total", allUsages.size());
        Map<String, Integer> usageStatusMap = new HashMap<>();
        for (UsageStatus status : UsageStatus.values()) {
            usageStatusMap.put(status.name(), (int) allUsages.stream()
                    .filter(u -> u.getStatus() == status).count());
        }
        usageStats.put("statusDistribution", usageStatusMap);
        result.put("usage", usageStats);

        Map<String, Object> disposalStats = new HashMap<>();
        List<WasteDisposal> allDisposals = wasteDisposalRepository.findAll();
        disposalStats.put("total", allDisposals.size());
        Map<String, Integer> disposalStatusMap = new HashMap<>();
        for (DisposalStatus status : DisposalStatus.values()) {
            disposalStatusMap.put(status.name(), (int) allDisposals.stream()
                    .filter(d -> d.getStatus() == status).count());
        }
        disposalStats.put("statusDistribution", disposalStatusMap);
        result.put("disposal", disposalStats);

        return result;
    }

    private int countLicensePermitsByCreateTimeBetween(LocalDateTime start, LocalDateTime end) {
        List<LicensePermit> list = licensePermitRepository.findAll();
        return (int) list.stream()
                .filter(p -> p.getCreateTime() != null
                        && !p.getCreateTime().isBefore(start)
                        && !p.getCreateTime().isAfter(end))
                .count();
    }

    private int countTransportPlansByCreateTimeBetween(LocalDateTime start, LocalDateTime end) {
        List<TransportPlan> list = transportPlanRepository.findAll();
        return (int) list.stream()
                .filter(p -> p.getCreateTime() != null
                        && !p.getCreateTime().isBefore(start)
                        && !p.getCreateTime().isAfter(end))
                .count();
    }

    private int countAlarmsByTypeAndCreateTimeBetween(List<AlarmType> types, LocalDateTime start, LocalDateTime end) {
        List<Alarm> list = alarmRepository.findAll();
        return (int) list.stream()
                .filter(a -> types.contains(a.getAlarmType())
                        && a.getCreateTime() != null
                        && !a.getCreateTime().isBefore(start)
                        && !a.getCreateTime().isAfter(end))
                .count();
    }

    private int countChemicalUsagesByStatusAndCreateTimeBetween(UsageStatus status, LocalDateTime start, LocalDateTime end) {
        List<ChemicalUsage> list = chemicalUsageRepository.findAll();
        return (int) list.stream()
                .filter(u -> u.getStatus() == status
                        && u.getCreateTime() != null
                        && !u.getCreateTime().isBefore(start)
                        && !u.getCreateTime().isAfter(end))
                .count();
    }

    private int countWasteDisposalsByStatusAndDisposalTimeBetween(DisposalStatus status, LocalDateTime start, LocalDateTime end) {
        List<WasteDisposal> list = wasteDisposalRepository.findAll();
        return (int) list.stream()
                .filter(d -> d.getStatus() == status
                        && d.getDisposalTime() != null
                        && !d.getDisposalTime().isBefore(start)
                        && !d.getDisposalTime().isAfter(end))
                .count();
    }

    private int countAlarmsByLevelInAndCreateTimeBetween(List<AlarmLevel> levels, LocalDateTime start, LocalDateTime end) {
        List<Alarm> list = alarmRepository.findAll();
        return (int) list.stream()
                .filter(a -> levels.contains(a.getLevel())
                        && a.getCreateTime() != null
                        && !a.getCreateTime().isBefore(start)
                        && !a.getCreateTime().isAfter(end))
                .count();
    }

    private int calculateAvgResponseTime(LocalDateTime start, LocalDateTime end) {
        List<Alarm> list = alarmRepository.findAll();
        List<Long> durations = new ArrayList<>();
        for (Alarm alarm : list) {
            if (alarm.getStatus() == AlarmStatus.RESOLVED
                    && alarm.getCreateTime() != null
                    && alarm.getProcessTime() != null
                    && !alarm.getCreateTime().isBefore(start)
                    && !alarm.getCreateTime().isAfter(end)) {
                long minutes = Duration.between(alarm.getCreateTime(), alarm.getProcessTime()).toMinutes();
                durations.add(minutes);
            }
        }
        if (durations.isEmpty()) {
            return 0;
        }
        long sum = durations.stream().mapToLong(Long::longValue).sum();
        return (int) (sum / durations.size());
    }
}
