ALTER TABLE polls
    ADD COLUMN category_id BIGINT REFERENCES poll_categories(id) ON DELETE SET NULL;

CREATE INDEX idx_polls_category ON polls(category_id);
