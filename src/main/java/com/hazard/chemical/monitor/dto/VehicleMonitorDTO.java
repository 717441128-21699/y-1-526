package com.hazard.chemical.monitor.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleMonitorDTO {

    @NotNull
    private Long waybillId;

    @NotNull
    private String vehiclePlate;

    @NotNull
    private Double longitude;

    @NotNull
    private Double latitude;

    @NotNull
    private Double speed;

    @NotNull
    private Double tankTemperature;

    @NotNull
    private Double tankPressure;
}
