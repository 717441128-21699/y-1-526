package com.hazard.chemical.monitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleMonitorVO {

    private Long id;

    private String vehiclePlate;

    private Long waybillId;

    private Double longitude;

    private Double latitude;

    private Double speed;

    private Double tankTemperature;

    private Double tankPressure;

    private LocalDateTime reportTime;
}
