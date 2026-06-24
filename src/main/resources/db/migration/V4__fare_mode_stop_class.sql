-- fare_mode: FLAT or DISTANCE
ALTER TABLE routes ADD COLUMN IF NOT EXISTS fare_mode VARCHAR(10) NOT NULL DEFAULT 'DISTANCE'
    CHECK (fare_mode IN ('FLAT','DISTANCE'));

-- flat_fare: used when fare_mode = FLAT
ALTER TABLE routes ADD COLUMN IF NOT EXISTS flat_fare NUMERIC(8,2);

-- stop_class: affects discount eligibility / display
ALTER TABLE stops ADD COLUMN IF NOT EXISTS stop_class VARCHAR(10) NOT NULL DEFAULT 'REGULAR'
    CHECK (stop_class IN ('REGULAR','MAJOR','TERMINAL'));
