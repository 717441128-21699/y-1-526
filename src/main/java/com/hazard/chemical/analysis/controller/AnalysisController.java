package com.hazard.chemical.analysis.controller;

import com.hazard.chemical.analysis.service.AnalysisService;
import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.DailyReport;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/report/generate")
    public Result<DailyReport> generateDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportDate) {
        return Result.success(analysisService.generateDailyReport(reportDate));
    }

    @GetMapping("/report/list")
    public Result<List<DailyReport>> listReports(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(analysisService.listReports(startDate, endDate));
    }

    @GetMapping("/report/{id}")
    public Result<DailyReport> getReportById(@PathVariable Long id) {
        return Result.success(analysisService.getReportById(id));
    }

    @GetMapping("/report/export")
    public Result<String> exportReportsToExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(analysisService.exportReportsToExcel(startDate, endDate));
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getChainStatistics() {
        return Result.success(analysisService.getChainStatistics());
    }
}
