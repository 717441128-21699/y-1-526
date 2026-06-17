package com.hazard.chemical.transport.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TransportPlanApplyDTO {

    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    @NotNull(message = "化学品名称不能为空")
    private String chemicalName;

    @NotNull(message = "化学品类型不能为空")
    private String chemicalType;

    @NotNull(message = "重量不能为空")
    private Double weight;

    @NotNull(message = "起点不能为空")
    private String origin;

    @NotNull(message = "起点经度不能为空")
    private Double originLongitude;

    @NotNull(message = "起点纬度不能为空")
    private Double originLatitude;

    @NotNull(message = "终点不能为空")
    private String destination;

    @NotNull(message = "终点经度不能为空")
    private Double destLongitude;

    @NotNull(message = "终点纬度不能为空")
    private Double destLatitude;

    @NotNull(message = "出发时间不能为空")
    private LocalDateTime departureTime;

    @NotNull(message = "车牌号不能为空")
    private String vehiclePlate;

    @NotNull(message = "驾驶员ID不能为空")
    private Long driverId;

    @NotNull(message = "押运员ID不能为空")
    private Long escortId;

    private String vehicleType;

    private Integer cargoHazardLevel;
}
