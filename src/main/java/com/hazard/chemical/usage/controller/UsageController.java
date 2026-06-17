package com.hazard.chemical.usage.controller;

import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.ChemicalUsage;
import com.hazard.chemical.entity.ChemicalUsage.UsageStatus;
import com.hazard.chemical.usage.dto.ChemicalUsageVO;
import com.hazard.chemical.usage.dto.UsageApplyDTO;
import com.hazard.chemical.usage.dto.UsageApprovalDTO;
import com.hazard.chemical.usage.service.UsageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usage")
@RequiredArgsConstructor
public class UsageController {

    private final UsageService usageService;

    @PostMapping("/apply")
    public Result<ChemicalUsageVO> applyUsage(@Valid @RequestBody UsageApplyDTO dto) {
        return Result.success(usageService.applyUsage(dto));
    }

    @GetMapping("/{id}")
    public Result<ChemicalUsageVO> getById(@PathVariable Long id) {
        return Result.success(usageService.getById(id));
    }

    @GetMapping("/enterprise/{enterpriseId}")
    public Result<List<ChemicalUsage>> listByEnterprise(@PathVariable Long enterpriseId) {
        return Result.success(usageService.listByEnterprise(enterpriseId));
    }

    @GetMapping("/status/{status}")
    public Result<List<ChemicalUsage>> listByStatus(@PathVariable UsageStatus status) {
        return Result.success(usageService.listByStatus(status));
    }

    @PostMapping("/approve")
    public Result<ChemicalUsageVO> approveUsage(@Valid @RequestBody UsageApprovalDTO dto) {
        return Result.success(usageService.approveUsage(dto));
    }
}
