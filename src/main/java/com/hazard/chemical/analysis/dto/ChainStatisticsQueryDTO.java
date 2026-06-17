package com.hazard.chemical.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChainStatisticsQueryDTO {

    private LocalDate startDate;

    private LocalDate endDate;

    private String region;

    private String linkType;
}
