CREATE TABLE language (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);

CREATE TABLE community (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

INSERT INTO language (name)
SELECT DISTINCT language FROM recording;

ALTER TABLE recording ADD COLUMN language_id BIGINT;

UPDATE recording
SET language_id = language.id
FROM language
WHERE recording.language = language.name;

ALTER TABLE recording
ALTER COLUMN language_id SET NOT NULL;

ALTER TABLE recording
ADD FOREIGN KEY (language_id) REFERENCES language(id);

ALTER TABLE recording DROP COLUMN language;

ALTER TABLE recording ADD COLUMN recording BYTEA;

CREATE TABLE recording_community (
    id BIGSERIAL PRIMARY KEY,
    recording_id BIGINT NOT NULL REFERENCES recording(id),
    community_id BIGINT NOT NULL REFERENCES community(id),
    status VARCHAR(50) NOT NULL,
    UNIQUE (recording_id, community_id)
);