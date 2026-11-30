-- psql -v owner_id=<JWT sub> -f docs/sql/lab-6-demo.sql
\ir lab-5-demo.sql

INSERT INTO polls (id, owner_id, title, description, status, access_type,
                   anonymous, share_token, created_at, updated_at, category_id)
SELECT gen_random_uuid(), c.owner_id, sample.title, 'Spring Data lab sample',
       'DRAFT', 'PUBLIC', FALSE, gen_random_uuid(), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, c.id
FROM poll_categories c
CROSS JOIN (VALUES ('Spring Data demo A'), ('Spring Data demo B')) AS sample(title)
WHERE c.owner_id = :'owner_id' AND c.name = 'Spring'
  AND NOT EXISTS (
      SELECT 1 FROM polls p WHERE p.owner_id = c.owner_id AND p.title = sample.title
  );
