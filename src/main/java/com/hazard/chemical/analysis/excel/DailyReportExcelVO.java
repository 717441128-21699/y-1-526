package com.hazard.chemical.analysis.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DailyReportExcelVO {

    @ExcelProperty("日报ID")
    private Long id;

    @ExcelProperty("报告日期")
    private LocalDateTime reportDate;

    @ExcelProperty("区域")
    private String region;

    @ExcelProperty("事故总数")
    private Integer totalIncidents;

    @ExcelProperty("平均响应时长(分钟)")
    private Integer avgResponseTime;

    @ExcelProperty("合规率(%)")
    private Double complianceRate;

    @ExcelProperty("生产许可数")
    private Integer productionPermits;

    @ExcelProperty("运输计划数")
    private Integer transportPlans;

    @ExcelProperty("运输异常数")
    private Integer transportAbnormals;

    @ExcelProperty("领用预警数")
    private Integer usageWarnings;

    @ExcelProperty("处置完成数")
    private Integer disposals;

    @ExcelProperty("红色告警数")
    private Integer alarmLevelRed;

    @ExcelProperty("橙色告警数")
    private Integer alarmLevelOrange;

    @ExcelProperty("黄色告警数")
    private Integer alarmLevelYellow;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
