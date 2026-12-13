-- The logo of the brand (ADR 0032 and 0034): the file lives in the object storage; here, which
-- version it is (hash of its bytes) and its type. Both or none.
ALTER TABLE brand
    ADD COLUMN logo_version VARCHAR(16) CHECK (logo_version ~ '^[0-9a-f]{16}$'),
    ADD COLUMN logo_type    VARCHAR(10) CHECK (logo_type IN ('PNG', 'JPEG', 'WEBP')),
    ADD CONSTRAINT brand_logo_complete CHECK ((logo_version IS NULL) = (logo_type IS NULL));
