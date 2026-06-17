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
@Table(name = "daily_report")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class DailyReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_date")
    private LocalDateTime reportDate;

    @Column(name = "region")
    private String region;

    @Column(name = "total_incidents")
    private Integer totalIncidents;

    @Column(name = "avg_response_time")
    private Integer avgResponseTime;

    @Column(name = "compliance_rate")
    private Double complianceRate;

    @Column(name = "production_permits")
    private Integer productionPermits;

    @Column(name = "transport_plans")
    private Integer transportPlans;

    @Column(name = "transport_abnormals")
    private Integer transportAbnormals;

    @Column(name = "usage_warnings")
    private Integer usageWarnings;

    @Column(name = "disposals")
    private Integer disposals;

    @Column(name = "dept_safety_response_avg")
    private Integer deptSafetyResponseAvg;

    @Column(name = "dept_traffic_response_avg")
    private Integer deptTrafficResponseAvg;

    @Column(name = "dept_emergency_response_avg")
    private Integer deptEmergencyResponseAvg;

    @Column(name = "alarm_level_red")
    private Integer alarmLevelRed;

    @Column(name = "alarm_level_orange")
    private Integer alarmLevelOrange;

    @Column(name = "alarm_level_yellow")
    private Integer alarmLevelYellow;

    @Column(name = "alarm_level_blue")
    private Integer alarmLevelBlue;

    @Column(name = "alarm_level_green")
    private Integer alarmLevelGreen;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}
