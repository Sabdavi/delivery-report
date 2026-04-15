# Albert Heijn Backend Technical Assignment

## Assignment

The assignment is to implement a microservice using Spring boot. The expected REST endpoints schema is described below. \
The assignment is rather open-ended and expects you to think of code structure and implementation yourself. \
Follow the requirements below and be ready to support decisions made in implementing this service.

### Endpoints

<table>
<tr>
   <td>Endpoint</td><td>Description</td><td>Request body example</td><td>Response body example</td>
</tr>
<!-- POST /deliveries -->
<tr>
   <td>POST /deliveries</td>
   <td>

   Creates a new delivery. <br>`status` is only allowed to be `IN_PROGRESS` or `DELIVERED`. For status `IN_PROGRESS` the `finishedAt` field must be `null`. For status `DELIVERED` the `finishedAt` field must be provided.
 
   </td>
   <td>

   ```json
   {
      "vehicleId": "AHV-589",
      "address": "Example street 15A",
      "startedAt": "2023-10-09T12:45:34.678Z",
      "status": "IN_PROGRESS"
   }
   ```

   </td>
   <td>

   ```json
   {
      "id": "69201507-0ae4-4c56-ac2d-75fbe27efad8",
      "vehicleId": "AHV-589",
      "address": "Example street 15A",
      "startedAt": "2023-10-09T12:45:34.678Z",
      "finishedAt": null,
      "status": "IN_PROGRESS" 
   }
   ```

   </td>
</tr>

<!-- POST /deliveries/invoice -->
<tr>
   <td>POST /deliveries/invoice</td>
   <td>
   
   Uses third party service (as defined in the [mock api](#mock-api)) to send invoices to customers.
   
   </td>
   <td>

   ```json
   {
      "deliveryIds": [
         "7167fc04-0625-49fc-98a9-8785a4a32b60"
      ]
   }
   ```

   </td>
   <td>

   ```json
   [
      { 
         "deliveryId": "7167fc04-0625-49fc-98a9-8785a4a32b60",
         "invoiceId": "e891827f-487f-4884-a8c3-77316212b81b"
      }
   ]
   ```

   </td>
</tr>

<!-- GET /deliveries/business-summary -->
<tr>
   <td>GET /deliveries/business-summary</td>
   <td colspan="2">
   
   Business wants a summary of yesterday's deliveries (Amsterdam time).<br>The summary must include how many deliveries were **started**. The summary should also include the average time between delivery start. This means if there are 3 deliveries that started at `01:00`, `03:00` and `09:00` the time between starting deliveries is `2 hours` (01:00-03:00) and `6 hours` (03:00 - 09:00) so the average is `4 hours` or `240 minutes`
   
   </td>
   <td>

   ```json
   {
      "deliveries": 3,
      "averageMinutesBetweenDeliveryStart": 240
   }
   ```

   </td>
</tr>
</table>

## Mock API
A mock API is exposed on port `8000` which is defined in the [docker-compose file](./docker-compose.yml#L4), this mock API must not be modified. The endpoint exposed in this API is used for the `/deliveries/invoice` task. The mock API exposes the following endpoint.
<!-- POST /v1/invoices -->
<table>
<tr>
   <td>Endpoint</td><td>Request body example</td><td>Response body example</td>
</tr>
<tr>
   <td>POST /v1/invoices</td>
   <td>

   ```json
   {
      "deliveryId": "7167fc04-0625-49fc-98a9-8785a4a32b60",
      "address": "Example street 15A"
   }
   ```

   </td>
   <td>

   ```json
   {
      "id": "e891827f-487f-4884-a8c3-77316212b81b",
      "sent": true
   }
   ```

   </td>
</tr>
</table>



## Requirements
- We do not expect you to spend more than 3 hours on the assignment. You can add items to [**To-do and considerations**](#to-do-and-considerations) for anything that you wanted to do but did not have enough time to complete. In the follow-up interview this assignment will be discussed and you can elaborate/expand on decisions made in the assignment.
- Write the assignment in **Kotlin** if you are proficient with it. It's also possible to write the assignment in **Java**. However, we prefer **Kotlin** as it is our primary programming language.
- Use **Git** and commit often, so we can see the iterations made on the code.
- The above REST endpoints are implemented (also following the requirements in the description).
- The data is stored in a `database`, you can choose what type.
- This is a customer facing application, which means a website will use this data to display it to the user.
- Assume this is **production code** that will run in production at Albert Heijn and will be maintained/modified for a long time. Not all requirements for "production ready" are listed here, we expect you to decide what is necessary and to support your reasoning. Anything you weren't able to implement, think should be implemented, and other considerations should be added in the README under [**To-do and considerations**](#to-do-and-considerations).

## Where to start
- An empty application is already set up. You are expected to add the endpoint implementations yourself.
- [A docker-compose file](./docker-compose.yml) runs **WireMock** (mock invoice API), **MySQL**, and the **application** on port **8080**. Use `docker compose up --build`.
- **OpenAPI / Swagger UI** (springdoc): with the app running, open **`/swagger-ui.html`** on the same host and port as the API (e.g. `http://localhost:8080/swagger-ui.html`). The machine-readable spec is at **`/v3/api-docs`**.

### Configuration profiles

| Profile | When | Files loaded | Typical use |
|--------|------|----------------|-------------|
| **`dev`** (default) | `mvn spring-boot:run` or no `SPRING_PROFILES_ACTIVE` | `application.yml` + [`application-dev.yml`](src/main/resources/application-dev.yml) | MySQL on **localhost:3306**, invoice mock at **http://localhost:8000** (run WireMock via compose or separately). |
| **`docker`** | `SPRING_PROFILES_ACTIVE=docker` (set in [docker-compose](docker-compose.yml)) | `application.yml` + [`application-docker.yml`](src/main/resources/application-docker.yml) | MySQL host **`mysql`**, mock at **http://mock-api:8000**. JDBC URL and credentials can be overridden with **`SPRING_DATASOURCE_URL`**, **`SPRING_DATASOURCE_USERNAME`**, **`SPRING_DATASOURCE_PASSWORD`** (also set in compose to match the MySQL service). |

Shared settings (retries, HTTP client timeouts, app name) live in **`application.yml`** only. Environment-specific datasource and `invoice-service.url` are **not** duplicated in the base file.

### Database schema (Liquibase)

Schema changes are **versioned** with [Liquibase](https://www.liquibase.org/) instead of letting Hibernate create or alter tables at runtime.

| Item | Location |
|------|----------|
| Dependency | `liquibase-core` in [`pom.xml`](pom.xml) |
| Master changelog | [`src/main/resources/db/changelog/db.changelog-master.yaml`](src/main/resources/db/changelog/db.changelog-master.yaml) — includes the changesets below |
| Initial changeset | [`src/main/resources/db/changelog/changes/001-create-delivery.yaml`](src/main/resources/db/changelog/changes/001-create-delivery.yaml) — creates table **`delivery`** (UUID `id` as `BINARY(16)`, `ENUM` for `status`, timestamps as `DATETIME(6)`, etc.) |
| Spring Boot wiring | `spring.liquibase.change-log: classpath:db/changelog/db.changelog-master.yaml` in [`application.yml`](src/main/resources/application.yml) |
| Hibernate | `spring.jpa.hibernate.ddl-auto: validate` — Hibernate **checks** that entities match the database; it does **not** apply DDL. Liquibase runs first and applies pending changesets. |


## Design assumptions

- **Invoice API:** Calls to the mock `/v1/invoices` endpoint are synchronous from the caller’s perspective: `POST /deliveries/invoice` waits until all parallel invoice calls for the batch complete (or skip on failure).
- **Partial success:** Only deliveries in `DELIVERED` state are invoiced; IDs that are missing, not delivered, or invalid are skipped. If the downstream invoice API fails for some IDs after retries, the response may contain **fewer** `deliveryId` / `invoiceId` pairs than were requested—clients should compare requested IDs to the returned list.
- **Retries:** The invoice client uses Spring Retry with backoff for transient network and 5xx errors (see `retry.*` in configuration).
- **Database:** MySQL with JPA; the **schema is created and updated via Liquibase** changelogs, and Hibernate uses **`ddl-auto: validate`** so the ORM matches the migrated schema.
- **Business summary time zone:** “Yesterday” and delivery start times use **Europe/Amsterdam** (see `BusinessSummaryServiceImpl`).

## Business summary and `IN_PROGRESS`

The business summary counts deliveries **started** “yesterday” in Amsterdam time. The implementation filters by status **`IN_PROGRESS`** so the metric reflects **active** deliveries whose start time fell in that window. This differs from “all deliveries that happened yesterday”.

## To-do and considerations

- **Improve `POST /deliveries/invoice` response transparency:** Currently, invoices are only issued for deliveries in `DELIVERED` status. If a delivery ID is in `IN_PROGRESS`, missing, or if the downstream invoice service fails after all retries, the delivery ID is silently skipped. The caller only receives the list of successfully issued invoices with no indication of what went wrong for the others. A better approach would be to change the response structure to include **all requested delivery IDs**, each with a status (e.g. `SUCCESS`, `SKIPPED`, `FAILED`) and a `reason` field explaining why the invoice was not issued (e.g. `"Delivery is not in DELIVERED status"`, `"Invoice service unavailable after retries"`). This gives clients full visibility into partial failures instead of requiring them to diff the request and response lists manually.

- **Make `GET /deliveries/business-summary` asynchronous:** Currently the business summary is generated synchronously — the caller blocks until the computation completes. If the dataset grows (e.g. large number of deliveries), this can become slow and degrade the user experience or cause timeouts. A better approach is to adopt an **async job pattern**:
  1. The caller submits a `POST /deliveries/business-summary/jobs` request and immediately receives a `jobId` with status `PENDING` (HTTP `202 Accepted`).
  2. The summary is computed in the background.
  3. The caller polls `GET /deliveries/business-summary/jobs/{jobId}` to check the status (`PENDING`, `IN_PROGRESS`, `COMPLETED`, `FAILED`) and retrieve the result once ready.
  
  This decouples the computation time from the HTTP response time and makes the API more resilient under load.

- It would be good to add Liquibase migrations for **Oracle** or **Microsoft SQL Server** if the service must run against those databases (types and DDL differ from MySQL).


## Sending in the assignment
- We expect a docker compose file that we can run with `docker-compose up` which should start up a functional application at port 8080 (including dependencies like a database).
- Create a pull request with your changes. Notify us via e-mail when the assignment is ready for review.

Thank you for your interest and time invested into making this assignment.
