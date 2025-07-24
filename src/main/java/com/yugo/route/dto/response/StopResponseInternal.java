package com.yugo.route.dto.response;


import com.yugo.route.model.Stop;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Point;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StopResponseInternal {
    private UUID stopId;
    private String code;
    private String name;
    private String landmark;
    private Double latitude;
    private Double longitude;

}