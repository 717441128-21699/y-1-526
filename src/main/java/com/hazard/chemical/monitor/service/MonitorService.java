package com.hazard.chemical.monitor.service;

import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.entity.Alarm.AlarmLevel;
import com.hazard.chemical.repository.AlarmRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonitorService {

    private final AlarmRepository alarmRepository;

    @Transactional
    public void upgradeAlarm(Long alarmId) {
        alarmRepository.findById(alarmId).ifPresent(alarm -> {
            if (alarm.getUpgradeCount() == null) {
                alarm.setUpgradeCount(0);
            }
            if (alarm.getUpgradeCount() < 4) {
                AlarmLevel currentLevel = alarm.getLevel();
                AlarmLevel newLevel = upgradeLevel(currentLevel);
                if (newLevel != currentLevel) {
                    alarm.setLevel(newLevel);
                }
                alarm.setUpgradeCount(alarm.getUpgradeCount() + 1);
                alarmRepository.save(alarm);
                log.info("告警 {} 升级成功，当前级别: {}，升级次数: {}", alarmId, alarm.getLevel(), alarm.getUpgradeCount());
            }
        });
    }

    private AlarmLevel upgradeLevel(AlarmLevel current) {
        return switch (current) {
            case GREEN -> AlarmLevel.BLUE;
            case BLUE -> AlarmLevel.YELLOW;
            case YELLOW -> AlarmLevel.ORANGE;
            case ORANGE -> AlarmLevel.RED;
            case RED -> AlarmLevel.RED;
        };
    }
}
