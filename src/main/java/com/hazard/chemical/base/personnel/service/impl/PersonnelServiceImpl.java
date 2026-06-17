package com.hazard.chemical.base.personnel.service.impl;

import com.hazard.chemical.base.personnel.service.PersonnelService;
import com.hazard.chemical.common.BusinessException;
import com.hazard.chemical.entity.Personnel;
import com.hazard.chemical.entity.Personnel.PersonnelType;
import com.hazard.chemical.repository.PersonnelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PersonnelServiceImpl implements PersonnelService {

    private final PersonnelRepository personnelRepository;

    @Override
    @Transactional
    public Personnel createPersonnel(Personnel personnel) {
        return personnelRepository.save(personnel);
    }

    @Override
    @Transactional
    public Personnel updatePersonnel(Long id, Personnel personnel) {
        Personnel existing = personnelRepository.findById(id)
                .orElseThrow(() -> new BusinessException("人员不存在"));

        if (personnel.getEnterpriseId() != null) {
            existing.setEnterpriseId(personnel.getEnterpriseId());
        }
        if (personnel.getName() != null) {
            existing.setName(personnel.getName());
        }
        if (personnel.getIdCard() != null) {
            existing.setIdCard(personnel.getIdCard());
        }
        if (personnel.getPhone() != null) {
            existing.setPhone(personnel.getPhone());
        }
        if (personnel.getType() != null) {
            existing.setType(personnel.getType());
        }
        if (personnel.getLicenseNumber() != null) {
            existing.setLicenseNumber(personnel.getLicenseNumber());
        }
        if (personnel.getLicenseExpireDate() != null) {
            existing.setLicenseExpireDate(personnel.getLicenseExpireDate());
        }

        return personnelRepository.save(existing);
    }

    @Override
    public Personnel getById(Long id) {
        return personnelRepository.findById(id)
                .orElseThrow(() -> new BusinessException("人员不存在"));
    }

    @Override
    public List<Personnel> listByEnterprise(Long enterpriseId) {
        return personnelRepository.findByEnterpriseId(enterpriseId);
    }

    @Override
    public List<Personnel> listByType(PersonnelType type) {
        return personnelRepository.findByType(type);
    }

    @Override
    public List<Personnel> listAll() {
        return personnelRepository.findAll();
    }

    @Override
    @Transactional
    public void deletePersonnel(Long id) {
        Personnel existing = personnelRepository.findById(id)
                .orElseThrow(() -> new BusinessException("人员不存在"));
        personnelRepository.delete(existing);
    }

    @Override
    public Map<String, Object> checkLicenseExpire(Long personnelId) {
        Personnel personnel = personnelRepository.findById(personnelId)
                .orElseThrow(() -> new BusinessException("人员不存在"));

        Map<String, Object> result = new HashMap<>();

        if (personnel.getLicenseExpireDate() == null) {
            result.put("expired", false);
            result.put("daysLeft", null);
            return result;
        }

        LocalDateTime now = LocalDateTime.now();
        long daysLeft = ChronoUnit.DAYS.between(now.toLocalDate(), personnel.getLicenseExpireDate().toLocalDate());

        result.put("expired", daysLeft < 0);
        result.put("daysLeft", (int) daysLeft);
        return result;
    }

    @Override
    public List<Personnel> listExpiringPersonnels(int daysWithin) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(daysWithin);
        return personnelRepository.findByLicenseExpireDateBetween(now, end);
    }
}
