-- The brand of the business (ADR 0032): one row per installation, id 1. Until the admin sets it,
-- the service answers with the brand of erre.
CREATE TABLE brand (
    id              SMALLINT     PRIMARY KEY CHECK (id = 1),
    name            VARCHAR(60)  NOT NULL CHECK (length(trim(name)) > 0),
    primary_color   VARCHAR(7)   NOT NULL CHECK (primary_color ~ '^#[0-9a-f]{6}$'),
    secondary_color VARCHAR(7)   CHECK (secondary_color ~ '^#[0-9a-f]{6}$'),
    tertiary_color  VARCHAR(7)   CHECK (tertiary_color ~ '^#[0-9a-f]{6}$'),
    created_by      VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ
);
