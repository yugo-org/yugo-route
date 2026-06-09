-- Enable critical extensions
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "postgis";

-- Master list of all physical stops
CREATE TABLE stops (
                       stop_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       code VARCHAR(10) UNIQUE NOT NULL CHECK (code ~ '^STP\d{3}$'),
    name TEXT NOT NULL,
    location GEOMETRY(POINT, 4326) NOT NULL,
    landmark TEXT, -- e.g. "Opposite Bhatbhateni"
    detection_radius INT DEFAULT 100 -- meters
);

-- Transport routes
CREATE TABLE routes (
                        route_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        code VARCHAR(5) UNIQUE NOT NULL CHECK (code ~ '^R\d{2}$'), -- e.g. R01
    name TEXT NOT NULL,
    base_fare NUMERIC(8,2) NOT NULL DEFAULT 18.00,
    fare_per_km NUMERIC(8,2) DEFAULT 2.50,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Ordered stops per route with distances
CREATE TABLE route_stops (
                             route_id UUID REFERENCES routes ON DELETE CASCADE,
                             stop_id UUID REFERENCES stops ON DELETE CASCADE,
                             sequence INT NOT NULL CHECK (sequence > 0),
                             distance_from_start NUMERIC(8,2), -- in km
                             PRIMARY KEY (route_id, stop_id),
                             UNIQUE (route_id, sequence)
);

-- Indexes for performance
CREATE INDEX idx_stops_geo ON stops USING GIST (location);
CREATE INDEX idx_route_stops_sequence ON route_stops(route_id, sequence);
