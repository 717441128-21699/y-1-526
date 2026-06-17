package com.hazard.chemical.monitor.dto;

import com.hazard.chemical.entity.Alarm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlarmVO {

    private Long id;

    private String alarmNo;

    private Long waybillId;

    private Alarm.AlarmType alarmType;

    private Alarm.AlarmLevel level;

    private Double longitude;

    private Double latitude;

    private String description;

    private Alarm.AlarmStatus status;

    private Alarm.AssignedDept assignedDept;

    private Long assignedPersonId;

    private String assignedPersonName;

    private LocalDateTime processTime;

    private String processResult;

    private Integer upgradeCount;

    private LocalDateTime createTime;

    private Integer processProgress;

    private List<String> processLogs;

    private LocalDateTime estimatedResolveTime;

    private Double distanceToTeam;

    private String assignedTeamName;

    private LocalDateTime estimatedArrivalTime;
}
