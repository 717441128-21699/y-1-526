package com.hazard.chemical.disposal.controller;

import com.hazard.chemical.common.Result;
import com.hazard.chemical.disposal.dto.WasteApplyDTO;
import com.hazard.chemical.disposal.dto.WasteDisposalVO;
import com.hazard.chemical.disposal.service.DisposalService;
import com.hazard.chemical.entity.WasteDisposal;
import com.hazard.chemical.entity.WasteDisposal.DisposalStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disposal")
@RequiredArgsConstructor
public class DisposalController {

    private final DisposalService disposalService;

    @PostMapping("/apply")
    public Result<WasteDisposalVO> applyDisposal(@Valid @RequestBody WasteApplyDTO dto) {
        return Result.success(disposalService.applyDisposal(dto));
    }

    @PostMapping("/match/{id}")
    public Result<WasteDisposalVO> matchQualifiedEnterprise(@PathVariable Long id) {
        return Result.success(disposalService.matchQualifiedEnterprise(id));
    }

    @PostMapping("/transfer/{id}")
    public Result<WasteDisposalVO> startTransfer(@PathVariable Long id) {
        return Result.success(disposalService.startTransfer(id));
    }

    @PostMapping("/complete/{id}")
    public Result<WasteDisposalVO> completeDisposal(@PathVariable Long id) {
        return Result.success(disposalService.completeDisposal(id));
    }

    @GetMapping("/{id}")
    public Result<WasteDisposalVO> getById(@PathVariable Long id) {
        return Result.success(disposalService.getById(id));
    }

    @GetMapping("/enterprise/{enterpriseId}")
    public Result<List<WasteDisposal>> listByEnterprise(@PathVariable Long enterpriseId) {
        return Result.success(disposalService.listByEnterprise(enterpriseId));
    }

    @GetMapping("/disposal-enterprise/{disposalEnterpriseId}")
    public Result<List<WasteDisposal>> listByDisposalEnterprise(@PathVariable Long disposalEnterpriseId) {
        return Result.success(disposalService.listByDisposalEnterprise(disposalEnterpriseId));
    }

    @GetMapping("/status/{status}")
    public Result<List<WasteDisposal>> listByStatus(@PathVariable DisposalStatus status) {
        return Result.success(disposalService.listByStatus(status));
    }
}
