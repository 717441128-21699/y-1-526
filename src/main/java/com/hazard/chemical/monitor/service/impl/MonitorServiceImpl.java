package com.hazard.chemical.monitor.service.impl;

import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.entity.Alarm.AlarmLevel;
import com.hazard.chemical.entity.Alarm.AlarmStatus;
import com.hazard.chemical.entity.Alarm.AlarmType;
import com.hazard.chemical.entity.Alarm.AssignedDept;
import com.hazard.chemical.entity.TransportPlan;
import com.hazard.chemical.entity.TransportWaybill;
import com.hazard.chemical.entity.VehicleMonitor;
import com.hazard.chemical.monitor.dto.AlarmProcessDTO;
import com.hazard.chemical.monitor.dto.AlarmVO;
import com.hazard.chemical.monitor.dto.VehicleMonitorDTO;
import com.hazard.chemical.monitor.dto.VehicleMonitorVO;
import com.hazard.chemical.monitor.service.MonitorService;
import com.hazard.chemical.repository.AlarmRepository;
import com.hazard.chemical.repository.TransportPlanRepository;
import com.hazard.chemical.repository.TransportWaybillRepository;
import com.hazard.chemical.repository.VehicleMonitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final VehicleMonitorRepository vehicleMonitorRepository;
    private final AlarmRepository alarmRepository;
    private final TransportWaybillRepository transportWaybillRepository;
    private final TransportPlanRepository transportPlanRepository;

    private static final double AVERAGE_SPEED_KMH = 40.0;

    private static final List<TeamPoint> TRAFFIC_POLICE_TEAMS = Arrays.asList(
            new TeamPoint("交警一大队", 31.23, 121.47),
            new TeamPoint("交警二大队", 31.25, 121.45),
            new TeamPoint("交警三大队", 31.21, 121.50)
    );

    private static final List<TeamPoint> EMERGENCY_TEAMS = Arrays.asList(
            new TeamPoint("应急救援一中队", 31.22, 121.50),
            new TeamPoint("应急救援二中队", 31.24, 121.48),
            new TeamPoint("应急救援三中队", 31.20, 121.52)
    );

    private static class TeamPoint {
        String name;
        double lat;
        double lon;

        TeamPoint(String name, double lat, double lon) {
            this.name = name;
            this.lat = lat;
            this.lon = lon;
        }
    }

    @Override
    @Transactional
    public List<AlarmVO> reportData(VehicleMonitorDTO dto) {
        VehicleMonitor monitor = VehicleMonitor.builder()
                .waybillId(dto.getWaybillId())
                .vehiclePlate(dto.getVehiclePlate())
                .longitude(dto.getLongitude())
                .latitude(dto.getLatitude())
                .speed(dto.getSpeed())
                .tankTemperature(dto.getTankTemperature())
                .tankPressure(dto.getTankPressure())
                .reportTime(LocalDateTime.now())
                .build();
        vehicleMonitorRepository.save(monitor);

        List<AlarmVO> generatedAlarms = new ArrayList<>();
        Alarm routeDeviationAlarm = checkRouteDeviation(dto);
        if (routeDeviationAlarm != null) {
            assignNearestTeam(routeDeviationAlarm, dto.getLatitude(), dto.getLongitude());
            alarmRepository.save(routeDeviationAlarm);
            generatedAlarms.add(buildAlarmVO(routeDeviationAlarm));
        }

        Alarm temperatureAlarm = checkTemperatureAbnormal(dto);
        if (temperatureAlarm != null) {
            assignNearestTeam(temperatureAlarm, dto.getLatitude(), dto.getLongitude());
            alarmRepository.save(temperatureAlarm);
            generatedAlarms.add(buildAlarmVO(temperatureAlarm));
        }

        Alarm pressureAlarm = checkPressureAbnormal(dto);
        if (pressureAlarm != null) {
            assignNearestTeam(pressureAlarm, dto.getLatitude(), dto.getLongitude());
            alarmRepository.save(pressureAlarm);
            generatedAlarms.add(buildAlarmVO(pressureAlarm));
        }

        return generatedAlarms;
    }

    private Alarm checkRouteDeviation(VehicleMonitorDTO dto) {
        TransportWaybill waybill = transportWaybillRepository.findById(dto.getWaybillId())
                .orElseThrow(() -> new BusinessException("运单不存在"));
        TransportPlan plan = transportPlanRepository.findById(waybill.getPlanId())
                .orElseThrow(() -> new BusinessException("运输计划不存在"));

        double distance = pointToSegmentDistance(
                dto.getLatitude(), dto.getLongitude(),
                plan.getOriginLatitude(), plan.getOriginLongitude(),
                plan.getDestLatitude(), plan.getDestLongitude()
        );

        if (distance > 500) {
            AlarmLevel level;
            String description;
            if (distance >= 2000) {
                level = AlarmLevel.ORANGE;
                description = String.format("车辆路线严重偏离，偏离距离%.2f米，请立即处理", distance);
            } else if (distance >= 1000) {
                level = AlarmLevel.YELLOW;
                description = String.format("车辆路线中度偏离，偏离距离%.2f米，请关注", distance);
            } else {
                level = AlarmLevel.BLUE;
                description = String.format("车辆路线轻微偏离，偏离距离%.2f米，请留意", distance);
            }

            return Alarm.builder()
                    .alarmNo("GJ" + System.currentTimeMillis())
                    .waybillId(dto.getWaybillId())
                    .alarmType(AlarmType.ROUTE_DEVIATION)
                    .level(level)
                    .longitude(dto.getLongitude())
                    .latitude(dto.getLatitude())
                    .description(description)
                    .status(AlarmStatus.PENDING)
                    .assignedDept(AssignedDept.TRAFFIC_POLICE)
                    .upgradeCount(0)
                    .processProgress(0)
                    .build();
        }
        return null;
    }

    private Alarm checkTemperatureAbnormal(VehicleMonitorDTO dto) {
        double temp = dto.getTankTemperature();
        if (temp > 60) {
            AlarmLevel level;
            String description;
            if (temp >= 100) {
                level = AlarmLevel.RED;
                description = String.format("罐体温度严重异常，当前温度%.2f℃，存在爆炸风险，请立即处置", temp);
            } else if (temp >= 80) {
                level = AlarmLevel.ORANGE;
                description = String.format("罐体温度异常升高，当前温度%.2f℃，请立即处理", temp);
            } else {
                level = AlarmLevel.YELLOW;
                description = String.format("罐体温度偏高，当前温度%.2f℃，请关注", temp);
            }

            return Alarm.builder()
                    .alarmNo("GJ" + System.currentTimeMillis())
                    .waybillId(dto.getWaybillId())
                    .alarmType(AlarmType.TEMPERATURE_ABNORMAL)
                    .level(level)
                    .longitude(dto.getLongitude())
                    .latitude(dto.getLatitude())
                    .description(description)
                    .status(AlarmStatus.PENDING)
                    .assignedDept(AssignedDept.EMERGENCY_TEAM)
                    .upgradeCount(0)
                    .processProgress(0)
                    .build();
        }
        return null;
    }

    private Alarm checkPressureAbnormal(VehicleMonitorDTO dto) {
        double pressure = dto.getTankPressure();
        if (pressure > 1.5) {
            AlarmLevel level;
            String description;
            if (pressure >= 2.5) {
                level = AlarmLevel.RED;
                description = String.format("罐体压力严重异常，当前压力%.2fMPa，存在爆炸风险，请立即处置", pressure);
            } else if (pressure >= 2.0) {
                level = AlarmLevel.ORANGE;
                description = String.format("罐体压力异常升高，当前压力%.2fMPa，请立即处理", pressure);
            } else {
                level = AlarmLevel.YELLOW;
                description = String.format("罐体压力偏高，当前压力%.2fMPa，请关注", pressure);
            }

            return Alarm.builder()
                    .alarmNo("GJ" + System.currentTimeMillis())
                    .waybillId(dto.getWaybillId())
                    .alarmType(AlarmType.PRESSURE_ABNORMAL)
                    .level(level)
                    .longitude(dto.getLongitude())
                    .latitude(dto.getLatitude())
                    .description(description)
                    .status(AlarmStatus.PENDING)
                    .assignedDept(AssignedDept.EMERGENCY_TEAM)
                    .upgradeCount(0)
                    .processProgress(0)
                    .build();
        }
        return null;
    }

    private double pointToSegmentDistance(double lat, double lon,
                                          double segStartLat, double segStartLon,
                                          double segEndLat, double segEndLon) {
        double A = lat - segStartLat;
        double B = lon - segStartLon;
        double C = segEndLat - segStartLat;
        double D = segEndLon - segStartLon;

        double dot = A * C + B * D;
        double lenSq = C * C + D * D;
        double param = -1;
        if (lenSq != 0) {
            param = dot / lenSq;
        }

        double xx, yy;
        if (param < 0) {
            xx = segStartLat;
            yy = segStartLon;
        } else if (param > 1) {
            xx = segEndLat;
            yy = segEndLon;
        } else {
            xx = segStartLat + param * C;
            yy = segStartLon + param * D;
        }

        double dx = lat - xx;
        double dy = lon - yy;
        double degDistance = Math.sqrt(dx * dx + dy * dy);

        return degDistance * 111320;
    }

    private void assignNearestTeam(Alarm alarm, double lat, double lon) {
        List<TeamPoint> teams;
        if (alarm.getAlarmType() == AlarmType.ROUTE_DEVIATION) {
            alarm.setAssignedDept(AssignedDept.TRAFFIC_POLICE);
            teams = TRAFFIC_POLICE_TEAMS;
        } else {
            alarm.setAssignedDept(AssignedDept.EMERGENCY_TEAM);
            teams = EMERGENCY_TEAMS;
        }

        TeamPoint nearestTeam = null;
        double minDistance = Double.MAX_VALUE;

        for (TeamPoint team : teams) {
            double dist = haversineDistance(lat, lon, team.lat, team.lon);
            if (dist < minDistance) {
                minDistance = dist;
                nearestTeam = team;
            }
        }

        if (nearestTeam != null) {
            alarm.setAssignedTeamName(nearestTeam.name);
            double distanceKm = minDistance / 1000.0;
            double timeHours = distanceKm / AVERAGE_SPEED_KMH;
            long timeMinutes = (long) Math.ceil(timeHours * 60);
            alarm.setEstimatedArrivalTime(LocalDateTime.now().plusMinutes(timeMinutes));
        }
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    @Override
    public List<VehicleMonitorVO> getMonitorHistory(Long waybillId) {
        List<VehicleMonitor> monitors = vehicleMonitorRepository.findByWaybillId(waybillId);
        return monitors.stream().map(this::buildVehicleMonitorVO).toList();
    }

    @Override
    public VehicleMonitorVO getLatestMonitor(Long waybillId) {
        Optional<VehicleMonitor> monitorOpt = vehicleMonitorRepository.findTopByWaybillIdOrderByReportTimeDesc(waybillId);
        return monitorOpt.map(this::buildVehicleMonitorVO).orElse(null);
    }

    @Override
    public List<AlarmVO> listAlarmsByStatus(Alarm.AlarmStatus status) {
        List<Alarm> alarms = alarmRepository.findByStatus(status);
        return alarms.stream().map(this::buildAlarmVO).toList();
    }

    @Override
    public List<AlarmVO> listAlarmsByWaybill(Long waybillId) {
        List<Alarm> alarms = alarmRepository.findByWaybillId(waybillId);
        return alarms.stream().map(this::buildAlarmVO).toList();
    }

    @Override
    @Transactional
    public AlarmVO processAlarm(AlarmProcessDTO dto) {
        Alarm alarm = alarmRepository.findById(dto.getAlarmId())
                .orElseThrow(() -> new BusinessException("告警不存在"));

        if (alarm.getStatus() != AlarmStatus.PENDING) {
            throw new BusinessException("当前告警状态不允许处理");
        }

        alarm.setStatus(AlarmStatus.PROCESSING);
        alarm.setAssignedPersonId(dto.getAssignedPersonId());
        alarm.setAssignedPersonName(dto.getAssignedPersonName());
        alarm.setProcessProgress(10);
        alarmRepository.save(alarm);

        alarm.setProcessResult(dto.getProcessResult());
        alarm.setProcessTime(LocalDateTime.now());
        alarm.setStatus(AlarmStatus.RESOLVED);
        alarm.setProcessProgress(100);
        alarm = alarmRepository.save(alarm);

        return buildAlarmVO(alarm);
    }

    @Override
    @Transactional
    public AlarmVO upgradeAlarm(Long alarmId) {
        Alarm alarm = alarmRepository.findById(alarmId)
                .orElseThrow(() -> new BusinessException("告警不存在"));

        AlarmLevel currentLevel = alarm.getLevel();
        AlarmLevel newLevel = switch (currentLevel) {
            case GREEN -> AlarmLevel.BLUE;
            case BLUE -> AlarmLevel.YELLOW;
            case YELLOW -> AlarmLevel.ORANGE;
            case ORANGE -> AlarmLevel.RED;
            case RED -> AlarmLevel.RED;
        };

        alarm.setUpgradeCount(alarm.getUpgradeCount() == null ? 1 : alarm.getUpgradeCount() + 1);
        alarm.setLevel(newLevel);

        if (alarm.getAlarmType() == AlarmType.ROUTE_DEVIATION) {
            alarm.setAssignedDept(AssignedDept.TRAFFIC_POLICE);
        } else {
            alarm.setAssignedDept(AssignedDept.EMERGENCY_TEAM);
        }

        alarm.setStatus(AlarmStatus.PENDING);
        alarm = alarmRepository.save(alarm);

        return buildAlarmVO(alarm);
    }

    @Override
    public AlarmVO getAlarmById(Long id) {
        Alarm alarm = alarmRepository.findById(id)
                .orElseThrow(() -> new BusinessException("告警不存在"));
        return buildAlarmVO(alarm);
    }

    @Override
    @Transactional
    public AlarmVO startProcessAlarm(Long alarmId, Long personId, String personName) {
        Alarm alarm = alarmRepository.findById(alarmId)
                .orElseThrow(() -> new BusinessException("告警不存在"));

        if (alarm.getStatus() != AlarmStatus.PENDING) {
            throw new BusinessException("当前告警状态不允许开始处理");
        }

        alarm.setStatus(AlarmStatus.PROCESSING);
        alarm.setAssignedPersonId(personId);
        alarm.setAssignedPersonName(personName);
        alarm.setProcessProgress(10);

        String logEntry = String.format("[%s] %s 开始处理告警", LocalDateTime.now(), personName);
        appendProcessLog(alarm, logEntry);

        alarm = alarmRepository.save(alarm);
        return buildAlarmVO(alarm);
    }

    @Override
    @Transactional
    public AlarmVO progressAlarm(Long alarmId, Integer progress, String log) {
        Alarm alarm = alarmRepository.findById(alarmId)
                .orElseThrow(() -> new BusinessException("告警不存在"));

        if (alarm.getStatus() != AlarmStatus.PROCESSING) {
            throw new BusinessException("当前告警状态不允许更新进度");
        }

        if (progress != null) {
            if (progress < 0) {
                progress = 0;
            } else if (progress > 100) {
                progress = 100;
            }
            alarm.setProcessProgress(progress);

            if (progress >= 100) {
                alarm.setStatus(AlarmStatus.RESOLVED);
                alarm.setProcessTime(LocalDateTime.now());
                alarm.setProcessResult(log != null ? log : "处置完成");
            }
        }

        if (log != null && !log.isEmpty()) {
            String logEntry = String.format("[%s] %s", LocalDateTime.now(), log);
            appendProcessLog(alarm, logEntry);
        }

        alarm = alarmRepository.save(alarm);
        return buildAlarmVO(alarm);
    }

    @Override
    public AlarmVO getAlarmProgress(Long alarmId) {
        Alarm alarm = alarmRepository.findById(alarmId)
                .orElseThrow(() -> new BusinessException("告警不存在"));
        return buildAlarmVO(alarm);
    }

    private void appendProcessLog(Alarm alarm, String logEntry) {
        String currentDescription = alarm.getDescription();
        if (currentDescription == null || currentDescription.isEmpty()) {
            alarm.setDescription(logEntry);
        } else {
            alarm.setDescription(currentDescription + "|||" + logEntry);
        }
    }

    private List<String> parseProcessLogs(String description) {
        List<String> logs = new ArrayList<>();
        if (description == null || description.isEmpty()) {
            return logs;
        }
        String[] parts = description.split("\\|\\|\\|");
        for (int i = 1; i < parts.length; i++) {
            logs.add(parts[i]);
        }
        return logs;
    }

    private double calculateDistanceToTeam(Alarm alarm) {
        if (alarm.getAssignedTeamName() == null) {
            return 0.0;
        }

        List<TeamPoint> teams = alarm.getAssignedDept() == AssignedDept.TRAFFIC_POLICE
                ? TRAFFIC_POLICE_TEAMS : EMERGENCY_TEAMS;

        for (TeamPoint team : teams) {
            if (team.name.equals(alarm.getAssignedTeamName())) {
                return haversineDistance(
                        alarm.getLatitude(), alarm.getLongitude(),
                        team.lat, team.lon
                );
            }
        }
        return 0.0;
    }

    private VehicleMonitorVO buildVehicleMonitorVO(VehicleMonitor monitor) {
        return VehicleMonitorVO.builder()
                .id(monitor.getId())
                .vehiclePlate(monitor.getVehiclePlate())
                .waybillId(monitor.getWaybillId())
                .longitude(monitor.getLongitude())
                .latitude(monitor.getLatitude())
                .speed(monitor.getSpeed())
                .tankTemperature(monitor.getTankTemperature())
                .tankPressure(monitor.getTankPressure())
                .reportTime(monitor.getReportTime())
                .build();
    }

    private AlarmVO buildAlarmVO(Alarm alarm) {
        List<String> processLogs = parseProcessLogs(alarm.getDescription());
        double distanceToTeam = calculateDistanceToTeam(alarm);

        LocalDateTime estimatedResolveTime = null;
        if (alarm.getEstimatedArrivalTime() != null && alarm.getStatus() != AlarmStatus.RESOLVED) {
            estimatedResolveTime = alarm.getEstimatedArrivalTime().plusMinutes(30);
        }

        String baseDescription = alarm.getDescription();
        if (baseDescription != null && baseDescription.contains("|||")) {
            baseDescription = baseDescription.substring(0, baseDescription.indexOf("|||"));
        }

        return AlarmVO.builder()
                .id(alarm.getId())
                .alarmNo(alarm.getAlarmNo())
                .waybillId(alarm.getWaybillId())
                .alarmType(alarm.getAlarmType())
                .level(alarm.getLevel())
                .longitude(alarm.getLongitude())
                .latitude(alarm.getLatitude())
                .description(baseDescription)
                .status(alarm.getStatus())
                .assignedDept(alarm.getAssignedDept())
                .assignedPersonId(alarm.getAssignedPersonId())
                .assignedPersonName(alarm.getAssignedPersonName())
                .processTime(alarm.getProcessTime())
                .processResult(alarm.getProcessResult())
                .upgradeCount(alarm.getUpgradeCount())
                .createTime(alarm.getCreateTime())
                .processProgress(alarm.getProcessProgress())
                .processLogs(processLogs)
                .estimatedResolveTime(estimatedResolveTime)
                .distanceToTeam(distanceToTeam)
                .assignedTeamName(alarm.getAssignedTeamName())
                .estimatedArrivalTime(alarm.getEstimatedArrivalTime())
                .build();
    }
}
