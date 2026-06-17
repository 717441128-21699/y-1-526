package com.hazard.chemical.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatisticsResultVO {

    private Integer totalIncidents;

    private Integer avgResponseTime;

    private Double complianceRate;

    private Integer permitCount;

    private Integer transportCount;

    private Integer usageCount;

    private Integer disposalCount;

    private Integer alarmCount;

    private Map<String, Integer> alarmLevelDistribution;

    private Map<String, Integer> alarmTypeDistribution;

    private Map<String, Map<String, Object>> departmentResponseStats;

    private List<Map<String, Object>> trendData;

    private String region;

    private LocalDate startDate;

    private LocalDate endDate;
}
