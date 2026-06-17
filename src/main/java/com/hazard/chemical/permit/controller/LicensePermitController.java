package com.hazard.chemical.permit.controller;

import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.ApprovalRecord;
import com.hazard.chemical.entity.LicensePermit;
import com.hazard.chemical.permit.dto.LicenseApplyDTO;
import com.hazard.chemical.permit.dto.LicenseApprovalDTO;
import com.hazard.chemical.permit.dto.LicensePermitVO;
import com.hazard.chemical.permit.service.LicensePermitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permit")
@RequiredArgsConstructor
public class LicensePermitController {

    private final LicensePermitService licensePermitService;

    @PostMapping("/apply")
    public Result<LicensePermitVO> applyLicense(@Valid @RequestBody LicenseApplyDTO dto) {
        return Result.success(licensePermitService.applyLicense(dto));
    }

    @GetMapping("/{id}")
    public Result<LicensePermitVO> getPermitById(@PathVariable Long id) {
        return Result.success(licensePermitService.getPermitById(id));
    }

    @GetMapping("/enterprise/{enterpriseId}")
    public Result<List<LicensePermit>> listByEnterprise(@PathVariable Long enterpriseId) {
        return Result.success(licensePermitService.listByEnterprise(enterpriseId));
    }

    @GetMapping("/status/{status}")
    public Result<List<LicensePermit>> listByStatus(@PathVariable LicensePermit.PermitStatus status) {
        return Result.success(licensePermitService.listByStatus(status));
    }

    @PostMapping("/approve")
    public Result<LicensePermitVO> approveLicense(@Valid @RequestBody LicenseApprovalDTO dto) {
        return Result.success(licensePermitService.approveLicense(dto));
    }

    @PostMapping("/urge")
    public Result<Void> urgeApproval(@RequestParam Long permitId, @RequestParam ApprovalRecord.Department department) {
        licensePermitService.urgeApproval(permitId, department);
        return Result.success();
    }
}
