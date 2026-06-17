package com.hazard.chemical.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alarm")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Alarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alarm_no")
    private String alarmNo;

    @Column(name = "waybill_id")
    private Long waybillId;

    @Enumerated(EnumType.STRING)
    @Column(name = "alarm_type")
    private AlarmType alarmType;

    @Enumerated(EnumType.STRING)
    @Column(name = "level")
    private AlarmLevel level;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AlarmStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "assigned_dept")
    private AssignedDept assignedDept;

    @Column(name = "assigned_person_id")
    private Long assignedPersonId;

    @Column(name = "assigned_person_name")
    private String assignedPersonName;

    @Column(name = "process_time")
    private LocalDateTime processTime;

    @Column(name = "process_result")
    private String processResult;

    @Column(name = "upgrade_count")
    private Integer upgradeCount;

    @Column(name = "assigned_team_name")
    private String assignedTeamName;

    @Column(name = "estimated_arrival_time")
    private LocalDateTime estimatedArrivalTime;

    @Column(name = "process_progress")
    private Integer processProgress;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    public enum AlarmType {
        ROUTE_DEVIATION,
        TEMPERATURE_ABNORMAL,
        PRESSURE_ABNORMAL,
        OTHER
    }

    public enum AlarmLevel {
        GREEN,
        BLUE,
        YELLOW,
        ORANGE,
        RED
    }

    public enum AlarmStatus {
        PENDING,
        PROCESSING,
        RESOLVED
    }

    public enum AssignedDept {
        TRAFFIC_POLICE,
        EMERGENCY_TEAM,
        SAFETY_SUPERVISOR
    }
}
