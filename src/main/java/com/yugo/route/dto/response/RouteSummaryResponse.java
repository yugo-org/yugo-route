package com.yugo.route.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class RouteSummaryResponse {
    private UUID routeId;
    private String code;
    private String name;
    private Integer stopCount;
    private Boolean active;
}
