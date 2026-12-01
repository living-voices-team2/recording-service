CREATE TABLE recording (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    language VARCHAR(50) NOT NULL,
    consent_granted BOOLEAN NOT NULL,
    is_public BOOLEAN NOT NULL,
    owner VARCHAR(255) NOT NULL,
    version INTEGER NOT NULL
);