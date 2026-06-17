package com.hazard.chemical.transport.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonnelQualificationVO {

    private String licenseType;

    private String licenseNumber;

    private LocalDateTime licenseExpireDate;

    private Boolean valid;

    private String invalidReason;
}
