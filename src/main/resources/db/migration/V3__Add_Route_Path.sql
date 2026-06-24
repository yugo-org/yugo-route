ALTER TABLE yugo_route.routes ADD COLUMN IF NOT EXISTS path geometry(LineString,4326);
