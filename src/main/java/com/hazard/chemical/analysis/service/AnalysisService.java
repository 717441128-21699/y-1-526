package com.hazard.chemical.analysis.service;

import com.alibaba.excel.EasyExcel;
import com.hazard.chemical.analysis.dto.ChainStatisticsQueryDTO;
import com.hazard.chemical.analysis.dto.StatisticsResultVO;
import com.hazard.chemical.analysis.excel.DailyReportExcelVO;
import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.entity.Alarm.AlarmLevel;
import com.hazard.chemical.entity.Alarm.AlarmStatus;
import com.hazard.chemical.entity.Alarm.AlarmType;
import com.hazard.chemical.entity.Alarm.AssignedDept;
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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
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

        Map<AssignedDept, Integer> deptAvgResponseMap = calculateDeptAvgResponseTime(startOfDay, endOfDay);
        Map<AlarmLevel, Integer> levelCountMap = countAlarmsByLevel(startOfDay, endOfDay);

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
                .deptSafetyResponseAvg(deptAvgResponseMap.getOrDefault(AssignedDept.SAFETY_SUPERVISOR, 0))
                .deptTrafficResponseAvg(deptAvgResponseMap.getOrDefault(AssignedDept.TRAFFIC_POLICE, 0))
                .deptEmergencyResponseAvg(deptAvgResponseMap.getOrDefault(AssignedDept.EMERGENCY_TEAM, 0))
                .alarmLevelRed(levelCountMap.getOrDefault(AlarmLevel.RED, 0))
                .alarmLevelOrange(levelCountMap.getOrDefault(AlarmLevel.ORANGE, 0))
                .alarmLevelYellow(levelCountMap.getOrDefault(AlarmLevel.YELLOW, 0))
                .alarmLevelBlue(levelCountMap.getOrDefault(AlarmLevel.BLUE, 0))
                .alarmLevelGreen(levelCountMap.getOrDefault(AlarmLevel.GREEN, 0))
                .build();

        return dailyReportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public List<DailyReport> listReports(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        return dailyReportRepository.findByReportDateBetween(start, end);
    }

    @Transactional(readOnly = true)
    public DailyReport getReportById(Long id) {
        return dailyReportRepository.findById(id).orElse(null);
    }

    public String exportReportsToExcel(LocalDate startDate, LocalDate endDate) {
        List<DailyReport> reports = listReports(startDate, endDate);
        List<DailyReportExcelVO> voList = convertToExcelVO(reports);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String fileName = "日报统计_" + startDate.format(formatter) + "-" + endDate.format(formatter) + ".xlsx";
        String filePath = "d:/temp/" + fileName;

        EasyExcel.write(filePath, DailyReportExcelVO.class)
                .sheet("日报统计")
                .doWrite(voList);

        log.info("日报导出成功: {}", filePath);
        return filePath;
    }

    @Transactional(readOnly = true)
    public byte[] exportReportsToExcelBytes(LocalDate startDate, LocalDate endDate) throws IOException {
        List<DailyReport> reports = listReports(startDate, endDate);
        List<DailyReportExcelVO> voList = convertToExcelVO(reports);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, DailyReportExcelVO.class)
                    .sheet("日报统计")
                    .doWrite(voList);
            return outputStream.toByteArray();
        }
    }

    private List<DailyReportExcelVO> convertToExcelVO(List<DailyReport> reports) {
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
            vo.setAlarmLevelRed(report.getAlarmLevelRed());
            vo.setAlarmLevelOrange(report.getAlarmLevelOrange());
            vo.setAlarmLevelYellow(report.getAlarmLevelYellow());
            vo.setCreateTime(report.getCreateTime());
            voList.add(vo);
        }
        return voList;
    }

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
    public StatisticsResultVO getStatisticsByCondition(ChainStatisticsQueryDTO dto) {
        LocalDate startDate = dto.getStartDate();
        LocalDate endDate = dto.getEndDate();
        String region = dto.getRegion() != null ? dto.getRegion() : "全市";
        String linkType = dto.getLinkType();

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        return buildStatisticsResult(startDate, endDate, region, linkType, start, end);
    }

    @Transactional(readOnly = true)
    public StatisticsResultVO getStatisticsByRegion(String region, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        String actualRegion = region != null ? region : "全市";

        return buildStatisticsResult(startDate, endDate, actualRegion, null, start, end);
    }

    @Transactional(readOnly = true)
    public StatisticsResultVO getStatisticsByLink(String linkType, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        return buildStatisticsResult(startDate, endDate, "全市", linkType, start, end);
    }

    private StatisticsResultVO buildStatisticsResult(LocalDate startDate, LocalDate endDate, String region,
                                                     String linkType, LocalDateTime start, LocalDateTime end) {
        List<Alarm> alarms = filterAlarms(alarmRepository.findAll(), linkType, start, end);
        List<LicensePermit> permits = filterPermits(licensePermitRepository.findAll(), linkType, start, end);
        List<TransportPlan> transports = filterTransports(transportPlanRepository.findAll(), linkType, start, end);
        List<ChemicalUsage> usages = filterUsages(chemicalUsageRepository.findAll(), linkType, start, end);
        List<WasteDisposal> disposals = filterDisposals(wasteDisposalRepository.findAll(), linkType, start, end);

        int totalIncidents = (int) alarms.stream()
                .filter(a -> a.getLevel() == AlarmLevel.RED || a.getLevel() == AlarmLevel.ORANGE)
                .count();

        int avgResponseTime = calculateAvgResponseTimeFromAlarms(alarms);

        int transportAbnormalCount = (int) alarms.stream()
                .filter(a -> a.getAlarmType() == AlarmType.TEMPERATURE_ABNORMAL
                        || a.getAlarmType() == AlarmType.PRESSURE_ABNORMAL)
                .count();
        double complianceRate;
        if (transports.isEmpty()) {
            complianceRate = 100.0;
        } else {
            complianceRate = (1 - (double) transportAbnormalCount / transports.size()) * 100;
            complianceRate = Math.max(0, Math.min(100, complianceRate));
        }

        Map<String, Integer> alarmLevelDistribution = new HashMap<>();
        for (AlarmLevel level : AlarmLevel.values()) {
            alarmLevelDistribution.put(level.name(), (int) alarms.stream()
                    .filter(a -> a.getLevel() == level).count());
        }

        Map<String, Integer> alarmTypeDistribution = new HashMap<>();
        for (AlarmType type : AlarmType.values()) {
            alarmTypeDistribution.put(type.name(), (int) alarms.stream()
                    .filter(a -> a.getAlarmType() == type).count());
        }

        Map<String, Map<String, Object>> departmentResponseStats = calculateDepartmentResponseStats(alarms);

        List<Map<String, Object>> trendData = buildTrendData(startDate, endDate, linkType);

        return StatisticsResultVO.builder()
                .totalIncidents(totalIncidents)
                .avgResponseTime(avgResponseTime)
                .complianceRate(complianceRate)
                .permitCount(permits.size())
                .transportCount(transports.size())
                .usageCount(usages.size())
                .disposalCount(disposals.size())
                .alarmCount(alarms.size())
                .alarmLevelDistribution(alarmLevelDistribution)
                .alarmTypeDistribution(alarmTypeDistribution)
                .departmentResponseStats(departmentResponseStats)
                .trendData(trendData)
                .region(region)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }

    private List<Alarm> filterAlarms(List<Alarm> allAlarms, String linkType, LocalDateTime start, LocalDateTime end) {
        return allAlarms.stream()
                .filter(a -> a.getCreateTime() != null
                        && !a.getCreateTime().isBefore(start)
                        && !a.getCreateTime().isAfter(end))
                .filter(a -> linkType == null || "ALL".equals(linkType) || matchAlarmLinkType(a, linkType))
                .toList();
    }

    private boolean matchAlarmLinkType(Alarm alarm, String linkType) {
        return switch (linkType) {
            case "PERMIT" -> false;
            case "TRANSPORT" -> alarm.getAlarmType() == AlarmType.TEMPERATURE_ABNORMAL
                    || alarm.getAlarmType() == AlarmType.PRESSURE_ABNORMAL
                    || alarm.getAlarmType() == AlarmType.ROUTE_DEVIATION;
            case "USAGE" -> false;
            case "DISPOSAL" -> false;
            default -> true;
        };
    }

    private List<LicensePermit> filterPermits(List<LicensePermit> allPermits, String linkType,
                                              LocalDateTime start, LocalDateTime end) {
        if (linkType != null && !"ALL".equals(linkType) && !"PERMIT".equals(linkType)) {
            return List.of();
        }
        return allPermits.stream()
                .filter(p -> p.getCreateTime() != null
                        && !p.getCreateTime().isBefore(start)
                        && !p.getCreateTime().isAfter(end))
                .toList();
    }

    private List<TransportPlan> filterTransports(List<TransportPlan> allTransports, String linkType,
                                                 LocalDateTime start, LocalDateTime end) {
        if (linkType != null && !"ALL".equals(linkType) && !"TRANSPORT".equals(linkType)) {
            return List.of();
        }
        return allTransports.stream()
                .filter(t -> t.getCreateTime() != null
                        && !t.getCreateTime().isBefore(start)
                        && !t.getCreateTime().isAfter(end))
                .toList();
    }

    private List<ChemicalUsage> filterUsages(List<ChemicalUsage> allUsages, String linkType,
                                             LocalDateTime start, LocalDateTime end) {
        if (linkType != null && !"ALL".equals(linkType) && !"USAGE".equals(linkType)) {
            return List.of();
        }
        return allUsages.stream()
                .filter(u -> u.getCreateTime() != null
                        && !u.getCreateTime().isBefore(start)
                        && !u.getCreateTime().isAfter(end))
                .toList();
    }

    private List<WasteDisposal> filterDisposals(List<WasteDisposal> allDisposals, String linkType,
                                                LocalDateTime start, LocalDateTime end) {
        if (linkType != null && !"ALL".equals(linkType) && !"DISPOSAL".equals(linkType)) {
            return List.of();
        }
        return allDisposals.stream()
                .filter(d -> d.getDisposalTime() != null
                        && !d.getDisposalTime().isBefore(start)
                        && !d.getDisposalTime().isAfter(end))
                .toList();
    }

    private int calculateAvgResponseTimeFromAlarms(List<Alarm> alarms) {
        List<Long> durations = new ArrayList<>();
        for (Alarm alarm : alarms) {
            if (alarm.getStatus() == AlarmStatus.RESOLVED
                    && alarm.getCreateTime() != null
                    && alarm.getProcessTime() != null) {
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

    private Map<String, Map<String, Object>> calculateDepartmentResponseStats(List<Alarm> alarms) {
        Map<String, Map<String, Object>> result = new HashMap<>();

        for (AssignedDept dept : AssignedDept.values()) {
            Map<String, Object> deptStats = new HashMap<>();
            List<Alarm> deptAlarms = alarms.stream()
                    .filter(a -> a.getAssignedDept() == dept)
                    .toList();

            int disposalCount = (int) deptAlarms.stream()
                    .filter(a -> a.getStatus() == AlarmStatus.RESOLVED)
                    .count();

            int avgResponse = 0;
            List<Long> durations = new ArrayList<>();
            for (Alarm alarm : deptAlarms) {
                if (alarm.getStatus() == AlarmStatus.RESOLVED
                        && alarm.getCreateTime() != null
                        && alarm.getProcessTime() != null) {
                    long minutes = Duration.between(alarm.getCreateTime(), alarm.getProcessTime()).toMinutes();
                    durations.add(minutes);
                }
            }
            if (!durations.isEmpty()) {
                long sum = durations.stream().mapToLong(Long::longValue).sum();
                avgResponse = (int) (sum / durations.size());
            }

            deptStats.put("disposalCount", disposalCount);
            deptStats.put("avgResponseTime", avgResponse);
            deptStats.put("totalCount", deptAlarms.size());
            result.put(dept.name(), deptStats);
        }

        return result;
    }

    private List<Map<String, Object>> buildTrendData(LocalDate startDate, LocalDate endDate, String linkType) {
        List<Map<String, Object>> trendData = new ArrayList<>();
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            LocalDateTime dayStart = current.atStartOfDay();
            LocalDateTime dayEnd = current.atTime(23, 59, 59);

            List<Alarm> dayAlarms = filterAlarms(alarmRepository.findAll(), linkType, dayStart, dayEnd);
            List<TransportPlan> dayTransports = filterTransports(transportPlanRepository.findAll(), linkType, dayStart, dayEnd);

            int incidentCount = (int) dayAlarms.stream()
                    .filter(a -> a.getLevel() == AlarmLevel.RED || a.getLevel() == AlarmLevel.ORANGE)
                    .count();

            int transportAbnormal = (int) dayAlarms.stream()
                    .filter(a -> a.getAlarmType() == AlarmType.TEMPERATURE_ABNORMAL
                            || a.getAlarmType() == AlarmType.PRESSURE_ABNORMAL)
                    .count();

            double dayCompliance;
            if (dayTransports.isEmpty()) {
                dayCompliance = 100.0;
            } else {
                dayCompliance = (1 - (double) transportAbnormal / dayTransports.size()) * 100;
                dayCompliance = Math.max(0, Math.min(100, dayCompliance));
            }

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", current.toString());
            dayData.put("incidentCount", incidentCount);
            dayData.put("alarmCount", dayAlarms.size());
            dayData.put("complianceRate", dayCompliance);

            trendData.add(dayData);
            current = current.plusDays(1);
        }

        return trendData;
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

    private Map<AssignedDept, Integer> calculateDeptAvgResponseTime(LocalDateTime start, LocalDateTime end) {
        Map<AssignedDept, Integer> result = new HashMap<>();
        List<Alarm> list = alarmRepository.findAll();

        for (AssignedDept dept : AssignedDept.values()) {
            List<Long> durations = new ArrayList<>();
            for (Alarm alarm : list) {
                if (alarm.getAssignedDept() == dept
                        && alarm.getStatus() == AlarmStatus.RESOLVED
                        && alarm.getCreateTime() != null
                        && alarm.getProcessTime() != null
                        && !alarm.getCreateTime().isBefore(start)
                        && !alarm.getCreateTime().isAfter(end)) {
                    long minutes = Duration.between(alarm.getCreateTime(), alarm.getProcessTime()).toMinutes();
                    durations.add(minutes);
                }
            }
            if (!durations.isEmpty()) {
                long sum = durations.stream().mapToLong(Long::longValue).sum();
                result.put(dept, (int) (sum / durations.size()));
            } else {
                result.put(dept, 0);
            }
        }

        return result;
    }

    private Map<AlarmLevel, Integer> countAlarmsByLevel(LocalDateTime start, LocalDateTime end) {
        Map<AlarmLevel, Integer> result = new HashMap<>();
        List<Alarm> list = alarmRepository.findAll();

        for (AlarmLevel level : AlarmLevel.values()) {
            int count = (int) list.stream()
                    .filter(a -> a.getLevel() == level
                            && a.getCreateTime() != null
                            && !a.getCreateTime().isBefore(start)
                            && !a.getCreateTime().isAfter(end))
                    .count();
            result.put(level, count);
        }

        return result;
    }
}
