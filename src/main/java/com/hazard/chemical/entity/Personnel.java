package com.hazard.chemical.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "personnel")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Personnel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enterprise_id")
    private Long enterpriseId;

    @Column(name = "name")
    private String name;

    @Column(name = "id_card")
    private String idCard;

    @Column(name = "phone")
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private PersonnelType type;

    @Column(name = "license_number")
    private String licenseNumber;

    @Column(name = "license_expire_date")
    private LocalDateTime licenseExpireDate;

    @Column(name = "hazardous_license_number")
    private String hazardousLicenseNumber;

    @Column(name = "hazardous_license_expire_date")
    private LocalDateTime hazardousLicenseExpireDate;

    @Column(name = "driver_license_type")
    private String driverLicenseType;

    @CreatedDate
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    public enum PersonnelType {
        DRIVER,
        ESCORT,
        SUPERVISOR
    }
}
