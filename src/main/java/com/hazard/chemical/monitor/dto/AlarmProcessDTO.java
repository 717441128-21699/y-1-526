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
public class AlarmProcessDTO {

    @NotNull
    private Long alarmId;

    @NotNull
    private String processResult;

    private Long assignedPersonId;

    private String assignedPersonName;
}
