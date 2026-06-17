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
public class AlarmStartProcessDTO {

    @NotNull
    private Long alarmId;

    private Long personId;

    private String personName;
}
