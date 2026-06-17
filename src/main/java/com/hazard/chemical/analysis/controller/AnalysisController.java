package com.hazard.chemical.analysis.controller;

import com.hazard.chemical.analysis.dto.ChainStatisticsQueryDTO;
import com.hazard.chemical.analysis.dto.StatisticsResultVO;
import com.hazard.chemical.analysis.service.AnalysisService;
import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.DailyReport;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    @GetMapping("/report/download")
    public ResponseEntity<byte[]> downloadReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) throws IOException {
        byte[] data = analysisService.exportReportsToExcelBytes(startDate, endDate);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String fileName = "危化品全链条安全分析日报_" + startDate.format(formatter) + "-" + endDate.format(formatter) + ".xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", encodedFileName);
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getChainStatistics() {
        return Result.success(analysisService.getChainStatistics());
    }

    @PostMapping("/statistics/query")
    public Result<StatisticsResultVO> getStatisticsByCondition(@RequestBody ChainStatisticsQueryDTO dto) {
        return Result.success(analysisService.getStatisticsByCondition(dto));
    }

    @GetMapping("/statistics/region")
    public Result<StatisticsResultVO> getStatisticsByRegion(
            @RequestParam(required = false) String region,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(analysisService.getStatisticsByRegion(region, startDate, endDate));
    }

    @GetMapping("/statistics/link")
    public Result<StatisticsResultVO> getStatisticsByLink(
            @RequestParam String linkType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(analysisService.getStatisticsByLink(linkType, startDate, endDate));
    }
}
