CREATE TABLE fare_segments (
                               route_id UUID REFERENCES routes(route_id) ON DELETE CASCADE,
                               from_stop_id UUID REFERENCES stops(stop_id),
                               to_stop_id UUID REFERENCES stops(stop_id),
                               fare NUMERIC(8,2) NOT NULL,
                               PRIMARY KEY (route_id, from_stop_id, to_stop_id),
                               CONSTRAINT valid_segment CHECK (from_stop_id <> to_stop_id)
);

CREATE INDEX idx_fare_segments_route ON fare_segments(route_id);
