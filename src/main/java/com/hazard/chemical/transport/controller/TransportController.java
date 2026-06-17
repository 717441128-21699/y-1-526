package com.hazard.chemical.transport.controller;

import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.TransportPlan;
import com.hazard.chemical.entity.TransportWaybill;
import com.hazard.chemical.transport.dto.TransportPlanApplyDTO;
import com.hazard.chemical.transport.dto.TransportPlanVO;
import com.hazard.chemical.transport.dto.TransportWaybillVO;
import com.hazard.chemical.transport.service.TransportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transport")
@RequiredArgsConstructor
public class TransportController {

    private final TransportService transportService;

    @PostMapping("/plan/apply")
    public Result<TransportPlanVO> applyPlan(@RequestBody @Valid TransportPlanApplyDTO dto) {
        return Result.success(transportService.applyPlan(dto));
    }

    @GetMapping("/plan/{id}")
    public Result<TransportPlanVO> getPlanById(@PathVariable Long id) {
        return Result.success(transportService.getPlanById(id));
    }

    @GetMapping("/plan/enterprise/{enterpriseId}")
    public Result<List<TransportPlanVO>> listPlansByEnterprise(@PathVariable Long enterpriseId) {
        return Result.success(transportService.listPlansByEnterprise(enterpriseId));
    }

    @GetMapping("/plan/status/{status}")
    public Result<List<TransportPlanVO>> listPlansByStatus(@PathVariable TransportPlan.PlanStatus status) {
        return Result.success(transportService.listPlansByStatus(status));
    }

    @PostMapping("/plan/approve")
    public Result<TransportPlanVO> approvePlan(@RequestParam Long planId, @RequestParam Boolean approved) {
        return Result.success(transportService.approvePlan(planId, approved));
    }

    @GetMapping("/waybill/{id}")
    public Result<TransportWaybillVO> getWaybillById(@PathVariable Long id) {
        return Result.success(transportService.getWaybillById(id));
    }

    @GetMapping("/waybill/status/{status}")
    public Result<List<TransportWaybillVO>> listWaybillsByStatus(@PathVariable TransportWaybill.WaybillStatus status) {
        return Result.success(transportService.listWaybillsByStatus(status));
    }
}
