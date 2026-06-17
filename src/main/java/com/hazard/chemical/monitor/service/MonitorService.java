package com.hazard.chemical.monitor.service;

import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.monitor.dto.AlarmProcessDTO;
import com.hazard.chemical.monitor.dto.AlarmVO;
import com.hazard.chemical.monitor.dto.VehicleMonitorDTO;
import com.hazard.chemical.monitor.dto.VehicleMonitorVO;

import java.util.List;

public interface MonitorService {

    List<AlarmVO> reportData(VehicleMonitorDTO dto);

    List<VehicleMonitorVO> getMonitorHistory(Long waybillId);

    VehicleMonitorVO getLatestMonitor(Long waybillId);

    List<AlarmVO> listAlarmsByStatus(Alarm.AlarmStatus status);

    List<AlarmVO> listAlarmsByWaybill(Long waybillId);

    AlarmVO processAlarm(AlarmProcessDTO dto);

    AlarmVO upgradeAlarm(Long alarmId);

    AlarmVO getAlarmById(Long id);

    AlarmVO startProcessAlarm(Long alarmId, Long personId, String personName);

    AlarmVO progressAlarm(Long alarmId, Integer progress, String log);

    AlarmVO getAlarmProgress(Long alarmId);
}
