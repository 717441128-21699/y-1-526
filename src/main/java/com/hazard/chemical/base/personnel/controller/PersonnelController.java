package com.hazard.chemical.base.personnel.controller;

import com.hazard.chemical.base.personnel.service.PersonnelService;
import com.hazard.chemical.common.Result;
import com.hazard.chemical.entity.Personnel;
import com.hazard.chemical.entity.Personnel.PersonnelType;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personnel")
@RequiredArgsConstructor
public class PersonnelController {

    private final PersonnelService personnelService;

    @PostMapping
    public Result<Personnel> createPersonnel(@RequestBody Personnel personnel) {
        return Result.success(personnelService.createPersonnel(personnel));
    }

    @PutMapping("/{id}")
    public Result<Personnel> updatePersonnel(@PathVariable Long id, @RequestBody Personnel personnel) {
        return Result.success(personnelService.updatePersonnel(id, personnel));
    }

    @GetMapping("/{id}")
    public Result<Personnel> getById(@PathVariable Long id) {
        return Result.success(personnelService.getById(id));
    }

    @GetMapping
    public Result<List<Personnel>> listAll() {
        return Result.success(personnelService.listAll());
    }

    @GetMapping("/enterprise/{enterpriseId}")
    public Result<List<Personnel>> listByEnterprise(@PathVariable Long enterpriseId) {
        return Result.success(personnelService.listByEnterprise(enterpriseId));
    }

    @GetMapping("/type/{type}")
    public Result<List<Personnel>> listByType(@PathVariable PersonnelType type) {
        return Result.success(personnelService.listByType(type));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePersonnel(@PathVariable Long id) {
        personnelService.deletePersonnel(id);
        return Result.success();
    }

    @GetMapping("/{id}/expire-check")
    public Result<Map<String, Object>> checkLicenseExpire(@PathVariable Long id) {
        return Result.success(personnelService.checkLicenseExpire(id));
    }

    @GetMapping("/expiring/{days}")
    public Result<List<Personnel>> listExpiringPersonnels(@PathVariable int days) {
        return Result.success(personnelService.listExpiringPersonnels(days));
    }
}
