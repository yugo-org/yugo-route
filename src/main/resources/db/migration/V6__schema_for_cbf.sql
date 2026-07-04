-- Schema changes to properly hold CBF (FCCPTA) route data.
-- Runs BEFORE V7__cbf_import.sql (the data).
SET search_path TO yugo_route, public;

-- ── Operator: CBF ties every route to an operator (Sajha, Nepal Yatayat, ...) ──
ALTER TABLE routes ADD COLUMN IF NOT EXISTS operator_name TEXT;

-- ── Link the two directional rows of one physical corridor ──
ALTER TABLE routes ADD COLUMN IF NOT EXISTS corridor_code VARCHAR(10);
ALTER TABLE routes ADD COLUMN IF NOT EXISTS direction VARCHAR(10);
ALTER TABLE routes ADD COLUMN IF NOT EXISTS is_loop BOOLEAN DEFAULT FALSE;

-- direction check (add only if not already present)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.constraint_column_usage
        WHERE table_name = 'routes' AND constraint_name = 'routes_direction_check'
    ) THEN
        ALTER TABLE routes ADD CONSTRAINT routes_direction_check
            CHECK (direction IS NULL OR direction IN ('OUTBOUND','RETURN'));
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_routes_corridor ON routes(corridor_code);

-- ── Widen code limits: full-valley coverage can reach ~160 directional routes ──
ALTER TABLE routes DROP CONSTRAINT IF EXISTS routes_code_check;
ALTER TABLE routes ADD  CONSTRAINT routes_code_check CHECK (code ~ '^R\d{2,3}$');

ALTER TABLE stops DROP CONSTRAINT IF EXISTS stops_code_check;
ALTER TABLE stops ADD  CONSTRAINT stops_code_check  CHECK (code ~ '^STP\d{3,4}$');
