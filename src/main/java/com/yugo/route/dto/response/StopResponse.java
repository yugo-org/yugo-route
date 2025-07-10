package com.yugo.route.dto.response;


import com.yugo.route.model.Stop;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StopResponse {
    private UUID stopId;
    private String code;
    private String name;
    private String landmark;

    public static StopResponse fromEntity(Stop stop) {
        return StopResponse.builder()
                .stopId(stop.getStopId())
                .code(stop.getCode())
                .name(stop.getName())
                .landmark(stop.getLandmark())
                .build();
    }
}