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
public class AlarmProgressDTO {

    @NotNull
    private Long alarmId;

    private Integer progress;

    private String log;
}
