package com.yugo.route.dto.request;


import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class AddStopToRouteRequest {
    @NotNull
    private UUID stopId;

    @NotNull
    private Integer sequence;

    @NotNull
    private Integer distanceFromStart;
}
