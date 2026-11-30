-- psql -v owner_id=<JWT sub> -f docs/sql/lab-5-demo.sql
INSERT INTO poll_categories (owner_id, name)
VALUES (:'owner_id', 'Architecture'), (:'owner_id', 'Databases'), (:'owner_id', 'Spring')
ON CONFLICT (owner_id, name) DO NOTHING;
