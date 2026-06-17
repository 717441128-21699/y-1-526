package com.hazard.chemical.base.enterprise.controller;

import com.hazard.chemical.base.enterprise.service.EnterpriseService;
import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.Enterprise;
import com.hazard.chemical.entity.Enterprise.EnterpriseType;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enterprise")
@RequiredArgsConstructor
public class EnterpriseController {

    private final EnterpriseService enterpriseService;

    @PostMapping
    public Result<Enterprise> createEnterprise(@RequestBody Enterprise enterprise) {
        return Result.success(enterpriseService.createEnterprise(enterprise));
    }

    @PutMapping("/{id}")
    public Result<Enterprise> updateEnterprise(@PathVariable Long id, @RequestBody Enterprise enterprise) {
        return Result.success(enterpriseService.updateEnterprise(id, enterprise));
    }

    @GetMapping("/{id}")
    public Result<Enterprise> getEnterpriseById(@PathVariable Long id) {
        return Result.success(enterpriseService.getEnterpriseById(id));
    }

    @GetMapping
    public Result<List<Enterprise>> listAll() {
        return Result.success(enterpriseService.listAll());
    }

    @GetMapping("/type/{type}")
    public Result<List<Enterprise>> listByType(@PathVariable EnterpriseType type) {
        return Result.success(enterpriseService.listByType(type));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteEnterprise(@PathVariable Long id) {
        enterpriseService.deleteEnterprise(id);
        return Result.success();
    }

    @PutMapping("/{id}/certificate")
    public Result<Void> updateQualifyCertificate(@PathVariable Long id, @RequestBody Map<String, String> body) {
        enterpriseService.updateQualifyCertificate(id, body.get("certificateUrl"));
        return Result.success();
    }
}
