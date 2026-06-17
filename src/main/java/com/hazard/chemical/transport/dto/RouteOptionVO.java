package com.hazard.chemical.transport.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteOptionVO {

    private String name;

    private Double distance;

    private Integer duration;

    private RouteType routeType;

    private String restrictionInfo;

    private Double tollFee;

    private List<String> suitableCargoTypes;

    private Integer score;

    public enum RouteType {
        SHORTEST,
        AVOID_RESTRICTION,
        HIGHWAY
    }
}
