package com.hazard.chemical.transport.dto;

import com.hazard.chemical.entity.TransportWaybill;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportWaybillVO {

    private Long id;

    private Long planId;

    private String waybillNo;

    private String vehiclePlate;

    private String driverName;

    private String escortName;

    private LocalDateTime actualDepartureTime;

    private LocalDateTime actualArrivalTime;

    private TransportWaybill.WaybillStatus status;

    private LocalDateTime createTime;
}
