CREATE TABLE poll_categories (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id VARCHAR(255) NOT NULL,
    name VARCHAR(120) NOT NULL,
    CONSTRAINT uq_poll_categories_owner_name UNIQUE (owner_id, name)
);
