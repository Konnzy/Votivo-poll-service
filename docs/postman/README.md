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
