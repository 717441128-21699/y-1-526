package com.hazard.chemical.monitor.controller;

import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.monitor.dto.AlarmProcessDTO;
import com.hazard.chemical.monitor.dto.AlarmProgressDTO;
import com.hazard.chemical.monitor.dto.AlarmStartProcessDTO;
import com.hazard.chemical.monitor.dto.AlarmVO;
import com.hazard.chemical.monitor.dto.VehicleMonitorDTO;
import com.hazard.chemical.monitor.dto.VehicleMonitorVO;
import com.hazard.chemical.monitor.service.MonitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    @PostMapping("/report")
    public Result<List<AlarmVO>> reportData(@Valid @RequestBody VehicleMonitorDTO dto) {
        return Result.success(monitorService.reportData(dto));
    }

    @GetMapping("/history/{waybillId}")
    public Result<List<VehicleMonitorVO>> getMonitorHistory(@PathVariable Long waybillId) {
        return Result.success(monitorService.getMonitorHistory(waybillId));
    }

    @GetMapping("/latest/{waybillId}")
    public Result<VehicleMonitorVO> getLatestMonitor(@PathVariable Long waybillId) {
        return Result.success(monitorService.getLatestMonitor(waybillId));
    }

    @GetMapping("/alarm/{id}")
    public Result<AlarmVO> getAlarmById(@PathVariable Long id) {
        return Result.success(monitorService.getAlarmById(id));
    }

    @GetMapping("/alarm/status/{status}")
    public Result<List<AlarmVO>> listAlarmsByStatus(@PathVariable Alarm.AlarmStatus status) {
        return Result.success(monitorService.listAlarmsByStatus(status));
    }

    @GetMapping("/alarm/waybill/{waybillId}")
    public Result<List<AlarmVO>> listAlarmsByWaybill(@PathVariable Long waybillId) {
        return Result.success(monitorService.listAlarmsByWaybill(waybillId));
    }

    @PostMapping("/alarm/process")
    public Result<AlarmVO> processAlarm(@Valid @RequestBody AlarmProcessDTO dto) {
        return Result.success(monitorService.processAlarm(dto));
    }

    @PostMapping("/alarm/upgrade/{alarmId}")
    public Result<AlarmVO> upgradeAlarm(@PathVariable Long alarmId) {
        return Result.success(monitorService.upgradeAlarm(alarmId));
    }

    @PostMapping("/alarm/start-process")
    public Result<AlarmVO> startProcessAlarm(@Valid @RequestBody AlarmStartProcessDTO dto) {
        return Result.success(monitorService.startProcessAlarm(dto.getAlarmId(), dto.getPersonId(), dto.getPersonName()));
    }

    @PostMapping("/alarm/progress")
    public Result<AlarmVO> progressAlarm(@Valid @RequestBody AlarmProgressDTO dto) {
        return Result.success(monitorService.progressAlarm(dto.getAlarmId(), dto.getProgress(), dto.getLog()));
    }

    @GetMapping("/alarm/{id}/progress")
    public Result<AlarmVO> getAlarmProgress(@PathVariable Long id) {
        return Result.success(monitorService.getAlarmProgress(id));
    }
}
