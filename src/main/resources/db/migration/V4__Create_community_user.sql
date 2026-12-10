CREATE TABLE community_user (
    id BIGSERIAL PRIMARY KEY,
    community_id BIGINT NOT NULL REFERENCES community(id),
    username VARCHAR(255) NOT NULL,
    UNIQUE (community_id, username)
);