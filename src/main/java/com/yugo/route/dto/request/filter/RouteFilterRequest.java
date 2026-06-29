package com.yugo.route.dto.request.filter;

import lombok.Data;

import java.util.UUID;

@Data
public class RouteFilterRequest {
    private UUID routeId;
    private String name;
    private String code;

}
