package com.yugo.route.dto.request.filter;

import lombok.Data;

import java.util.UUID;

@Data
public class StopFilterRequest {
    private String name;       // partial match
    private String code;       // partial match
    private String stopClass;  // exact match: REGULAR, TERMINAL, etc.
}
