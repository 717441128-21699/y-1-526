package com.hazard.chemical.base.personnel.service;

import com.hazard.chemical.entity.Personnel;
import com.hazard.chemical.entity.Personnel.PersonnelType;

import java.util.List;
import java.util.Map;

public interface PersonnelService {

    Personnel createPersonnel(Personnel personnel);

    Personnel updatePersonnel(Long id, Personnel personnel);

    Personnel getById(Long id);

    List<Personnel> listByEnterprise(Long enterpriseId);

    List<Personnel> listByType(PersonnelType type);

    List<Personnel> listAll();

    void deletePersonnel(Long id);

    Map<String, Object> checkLicenseExpire(Long personnelId);

    List<Personnel> listExpiringPersonnels(int daysWithin);
}
