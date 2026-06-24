-- =============================================================
-- V5: Seed 2 real Kathmandu micro-bus routes
-- R01: Ratnapark → Kalanki  (~10 km, distance-based)
-- R02: Ratnapark → Patan Dhoka  (~4 km, flat fare)
-- =============================================================

-- ── STOPS ────────────────────────────────────────────────────
INSERT INTO stops (stop_id, code, name, location, detection_radius, landmark, stop_class) VALUES
  -- R01 stops
  ('11000000-0000-0000-0000-000000000001', 'STP001', 'Ratnapark',
   ST_SetSRID(ST_MakePoint(85.3155, 27.7033), 4326), 80, 'Main bus terminus, central Kathmandu', 'TERMINAL'),
  ('11000000-0000-0000-0000-000000000002', 'STP002', 'Jamal',
   ST_SetSRID(ST_MakePoint(85.3148, 27.7124), 4326), 80, 'Near Jamal chowk', 'REGULAR'),
  ('11000000-0000-0000-0000-000000000003', 'STP003', 'Maharajgunj',
   ST_SetSRID(ST_MakePoint(85.3280, 27.7306), 4326), 100, 'Maharajgunj chowk', 'MAJOR'),
  ('11000000-0000-0000-0000-000000000004', 'STP004', 'Balaju',
   ST_SetSRID(ST_MakePoint(85.2993, 27.7339), 4326), 100, 'Balaju Bypass', 'MAJOR'),
  ('11000000-0000-0000-0000-000000000005', 'STP005', 'Kalanki',
   ST_SetSRID(ST_MakePoint(85.2788, 27.6943), 4326), 100, 'Kalanki chowk, Ring Road junction', 'TERMINAL'),
  -- R02 stops (Ratnapark reused as STP001)
  ('11000000-0000-0000-0000-000000000006', 'STP006', 'Sundhara',
   ST_SetSRID(ST_MakePoint(85.3126, 27.6995), 4326), 80, 'Near Sundhara dharahara area', 'MAJOR'),
  ('11000000-0000-0000-0000-000000000007', 'STP007', 'Patan Gate',
   ST_SetSRID(ST_MakePoint(85.3228, 27.6791), 4326), 80, 'Mangalbazar gate entry', 'MAJOR'),
  ('11000000-0000-0000-0000-000000000008', 'STP008', 'Patan Dhoka',
   ST_SetSRID(ST_MakePoint(85.3215, 27.6757), 4326), 80, 'Patan Dhoka main square', 'TERMINAL')
ON CONFLICT (stop_id) DO NOTHING;

-- ── ROUTES ───────────────────────────────────────────────────
INSERT INTO routes (route_id, code, name, base_fare, fare_per_km, fare_mode, flat_fare, is_active) VALUES
  ('22000000-0000-0000-0000-000000000001', 'R01', 'Ratnapark - Kalanki',
   18.00, 2.50, 'DISTANCE', NULL, TRUE),
  ('22000000-0000-0000-0000-000000000002', 'R02', 'Ratnapark - Patan Dhoka',
   25.00, NULL, 'FLAT', 25.00, TRUE)
ON CONFLICT (route_id) DO NOTHING;

-- ── ROUTE_STOPS: R01 ─────────────────────────────────────────
INSERT INTO route_stops (route_id, stop_id, sequence, distance_from_start) VALUES
  ('22000000-0000-0000-0000-000000000001', '11000000-0000-0000-0000-000000000001', 1, 0.00),
  ('22000000-0000-0000-0000-000000000001', '11000000-0000-0000-0000-000000000002', 2, 1.10),
  ('22000000-0000-0000-0000-000000000001', '11000000-0000-0000-0000-000000000003', 3, 4.20),
  ('22000000-0000-0000-0000-000000000001', '11000000-0000-0000-0000-000000000004', 4, 7.30),
  ('22000000-0000-0000-0000-000000000001', '11000000-0000-0000-0000-000000000005', 5, 10.10)
ON CONFLICT DO NOTHING;

-- ── ROUTE_STOPS: R02 ─────────────────────────────────────────
INSERT INTO route_stops (route_id, stop_id, sequence, distance_from_start) VALUES
  ('22000000-0000-0000-0000-000000000002', '11000000-0000-0000-0000-000000000001', 1, 0.00),
  ('22000000-0000-0000-0000-000000000002', '11000000-0000-0000-0000-000000000006', 2, 0.50),
  ('22000000-0000-0000-0000-000000000002', '11000000-0000-0000-0000-000000000007', 3, 2.80),
  ('22000000-0000-0000-0000-000000000002', '11000000-0000-0000-0000-000000000008', 4, 3.90)
ON CONFLICT DO NOTHING;
