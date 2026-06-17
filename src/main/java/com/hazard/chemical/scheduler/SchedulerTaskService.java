package com.hazard.chemical.scheduler;

import com.hazard.chemical.analysis.service.AnalysisService;
import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.entity.Alarm.AlarmStatus;
import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.ApprovalRecord.ApprovalStatus;
import com.hazard.chemical.entity.PushMessage.MessageType;
import com.hazard.chemical.monitor.service.MonitorService;
import com.hazard.chemical.permit.service.LicensePermitService;
import com.hazard.chemical.push.service.PushService;
import com.hazard.chemical.repository.AlarmRepository;
import com.hazard.chemical.repository.ApprovalRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerTaskService {

    private final LicensePermitService licensePermitService;
    private final MonitorService monitorService;
    private final AnalysisService analysisService;
    private final PushService pushService;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final AlarmRepository alarmRepository;

    @Scheduled(cron = "0 */30 * * * ?")
    public void urgeApprovalTask() {
        log.info("开始执行审批超时催办任务");
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);
        List<ApprovalStatus> statuses = List.of(ApprovalStatus.PENDING, ApprovalStatus.URGED);

        for (ApprovalStatus status : statuses) {
            for (ApprovalRecord.Department dept : ApprovalRecord.Department.values()) {
                List<ApprovalRecord> records = approvalRecordRepository.findByDepartmentAndStatus(dept, status);
                for (ApprovalRecord record : records) {
                    if (record.getCreateTime() != null
                            && record.getCreateTime().isBefore(twoHoursAgo)
                            && (record.getUrgeCount() == null || record.getUrgeCount() < 3)) {
                        try {
                            licensePermitService.urgeApproval(record.getPermitId(), dept);
                            log.info("催办审批成功: permitId={}, department={}", record.getPermitId(), dept);
                        } catch (Exception e) {
                            log.error("催办审批失败: permitId={}, department={}, error={}",
                                    record.getPermitId(), dept, e.getMessage());
                        }
                    }
                }
            }
        }
        log.info("审批超时催办任务执行完成");
    }

    @Scheduled(cron = "0 */15 * * * ?")
    public void alarmUpgradeTask() {
        log.info("开始执行告警超时升级任务");
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);
        List<Alarm> pendingAlarms = alarmRepository.findByStatus(AlarmStatus.PENDING);

        for (Alarm alarm : pendingAlarms) {
            if (alarm.getCreateTime() != null
                    && alarm.getCreateTime().isBefore(thirtyMinutesAgo)
                    && (alarm.getUpgradeCount() == null || alarm.getUpgradeCount() < 4)) {
                try {
                    monitorService.upgradeAlarm(alarm.getId());
                    log.info("告警升级成功: alarmId={}", alarm.getId());
                } catch (Exception e) {
                    log.error("告警升级失败: alarmId={}, error={}", alarm.getId(), e.getMessage());
                }
            }
        }
        log.info("告警超时升级任务执行完成");
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyReportTask() {
        log.info("开始执行日报生成任务");
        try {
            LocalDate yesterday = LocalDate.now().minusDays(1);
            analysisService.generateDailyReport(yesterday);
            log.info("日报生成成功，日期: {}", yesterday);
        } catch (Exception e) {
            log.error("日报生成失败: {}", e.getMessage());
        }
        log.info("日报生成任务执行完成");
    }

    @Scheduled(cron = "0 */10 * * * ?")
    public void pushReminderTask() {
        log.info("开始执行应急中心告警提醒任务");
        try {
            Long pendingCount = alarmRepository.countByStatus(AlarmStatus.PENDING);
            if (pendingCount != null && pendingCount > 0) {
                String title = "待处理告警提醒";
                String content = "当前有 " + pendingCount + " 条待处理告警，请及时处理。";
                pushService.pushToEmergencyCenter(MessageType.ALARM, title, content, null);
                log.info("推送应急中心告警提醒成功，数量: {}", pendingCount);
            }
        } catch (Exception e) {
            log.error("推送应急中心告警提醒失败: {}", e.getMessage());
        }
        log.info("应急中心告警提醒任务执行完成");
    }
}
