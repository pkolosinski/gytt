CREATE TABLE pings (
    id TEXT PRIMARY KEY,
    message TEXT NOT NULL,
    updated_at BIGINT NOT NULL
);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_publication WHERE pubname = 'powersync') THEN
        CREATE PUBLICATION powersync FOR TABLE pings;
    ELSE
        ALTER PUBLICATION powersync ADD TABLE pings;
    END IF;
END $$;
