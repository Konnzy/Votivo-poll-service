# API lab collections

Run Postman against an isolated development instance of Poll Service. See the
[local startup instructions](../../README.md#run-locally) and the [OpenAPI contract](../api.json).

In Postman, import the collection and use a local environment with:

- `baseUrl` – the HTTP URL of Poll Service, e.g. `http://localhost:8082`.
- `accessToken` – a valid access token issued for audience `poll-service`, with realm role `user`. When calling a standalone service, use an unbound token from the local lab client.
- `internalAuth` – the configured gateway credential when testing a gateway-protected instance directly in the local lab. Leave it empty for a standalone lab instance.

Use the Collection Runner and keep the default request order. Credentials belong in the private local environment.

## Lab 4

[REST collection](lab-4.postman_collection.json) checks CRUD for an owned draft,
filtering with pagination, both PATCH media types, and expected error responses.
It also reads the draft after a failed PATCH to check that the earlier operation
in the same patch did not persist.

## Lab 5

Run the [JDBC collection](lab-5.postman_collection.json) once with
`POLL_CATEGORY_PERSISTENCE=jdbc-template` and once with
`POLL_CATEGORY_PERSISTENCE=jdbc-client`. Restart Poll Service after switching.
Both runs check CRUD, search and the generated identifier.

- **Commit a batch of two categories** creates two rows. **Confirm both rows
  committed** checks that both can be read.
- **Fail on the second insert** sends a new name followed by a duplicate. The
  service returns 409. **Verify first insert was rolled back** checks that the
  new name is absent.

After the application has run its Flyway migrations, you can populate an
isolated database with [sample categories](../sql/lab-5-demo.sql). Pass your
Postman access token's `sub` claim as the `owner_id` variable, for example:

```sh
psql -h localhost -p 5433 -U poll -d polls -v owner_id="<JWT sub>" -f docs/sql/lab-5-demo.sql
```

## Lab 6

Use `POLL_CATEGORY_PERSISTENCE=jpa` (the default in this branch) and run the
[JPA collection](lab-6.postman_collection.json). The collection demonstrates:

- A derived query using **Search by case-insensitive substring**.
- A named JPQL query using **Named JPQL finds an empty category**, then
  checking that the category disappears from the empty result after assignment.
- A JPQL query with `@Query` using **JPQL joins the first draft to the
  category** and repeating the query for a second draft in the same category.
- A successful batch and a failed batch. The API reads confirm both committed
  rows and confirm that the first insert of the failed batch was rolled back.

For an additional set of sample data, run [the lab 6 seed](../sql/lab-6-demo.sql)
after Flyway has run. It loads categories and assigns two draft polls to the
same category for the given owner.

```sh
psql -h localhost -p 5433 -U poll -d polls -v owner_id="<JWT sub>" -f docs/sql/lab-6-demo.sql
```
