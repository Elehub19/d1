CREATE TABLE images (
    path VARCHAR(44) PRIMARY KEY,
    media_type VARCHAR(32) NOT NULL,
    content BYTEA NOT NULL
);
