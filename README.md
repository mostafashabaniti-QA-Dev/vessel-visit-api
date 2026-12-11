# Vessel Visit API

A small REST API for the scheduling side of a port operations system: it keeps track of which
vessel is booked on which berth, when it arrives, when it sails, and what state the visit is in.

It is a single Spring Boot service with one entity, full CRUD, a status filter, bean validation,
a global exception handler and an in-memory H2 database. Built as a compact, readable example of
a layered Spring Boot API rather than a large application.

![The API driven from Swagger UI](docs/preview.gif)

**[Full demo (MP4)](docs/demo.mp4)**

## Stack

| Layer | Choice |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.3.5 (Web, Data JPA, Validation) |
| Build | Maven |
| Database | H2, in memory, recreated on every start |
| Tests | JUnit 5, Spring Boot Test, MockMvc |
| Docs | springdoc-openapi 2.6.0, Swagger UI |

## Project structure

```
src/main/java/com/mostafa/vesselvisit
├── VesselVisitApiApplication.java   entry point
├── domain/                          VesselVisit entity, VisitStatus enum
├── repository/                      Spring Data JPA repository
├── dto/                             request and response records (kept out of the entity)
├── service/                         business rules + the two domain exceptions
└── web/                             REST controller, global exception handler, error shape
src/main/resources
├── application.yml                  H2 and JPA configuration
├── schema.sql                       table, unique IMO number, status check constraint
└── data.sql                         four seed visits
src/test/java/.../web
└── VesselVisitControllerTest.java   13 MockMvc tests over the HTTP layer
```

## Requirements

- JDK 17 or newer (`java -version`)
- Maven 3.9 or newer (`mvn -version`)

## Run it

```bash
mvn spring-boot:run
```

The API starts on <http://localhost:8080>. If port 8080 is already taken, pick another one:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

The H2 console is available at <http://localhost:8080/h2-console> while the app is running:
JDBC URL `jdbc:h2:mem:vesselvisits`, user `sa`, empty password. The database is in memory, so
every restart goes back to the four seed rows in `data.sql`.

## Run the tests

```bash
mvn test
```

Result on a clean checkout:

```
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The tests boot the real Spring context against H2, call the endpoints through MockMvc and assert
on status codes and JSON. Each test runs in a transaction that is rolled back, so the seed data
is identical for every test.

What they cover:

| Area | Tests |
| --- | --- |
| Read | list all (ordered by ETA), filter by status, get one, 404 for a missing id |
| Write | create returns 201 with a `Location` header, update replaces the fields, delete returns 204 |
| Validation | blank vessel name and malformed IMO number return 400 with field errors, `etd` before `eta` is rejected |
| Conflicts | duplicate IMO number returns 409, unknown `status` query value returns 400 instead of 500 |

## Explore the API in the browser

With the app running, open <http://localhost:8080/swagger-ui.html>. Every endpoint is listed with
its parameters, its request body and the errors it can return, and **Try it out** sends a real
request to the running app, so you can create a visit and see it appear in the list without
writing any curl. The generated OpenAPI document itself is at
<http://localhost:8080/v3/api-docs>.

## Endpoints

Base path: `/api/v1/vessel-visits`

| Method | Path | Description | Success | Errors |
| --- | --- | --- | --- | --- |
| GET | `/api/v1/vessel-visits` | List every visit, earliest ETA first | 200 | — |
| GET | `/api/v1/vessel-visits?status=ARRIVED` | List visits with one status | 200 | 400 unknown status |
| GET | `/api/v1/vessel-visits/{id}` | Read one visit | 200 | 404 |
| POST | `/api/v1/vessel-visits` | Create a visit | 201 + `Location` | 400, 409 |
| PUT | `/api/v1/vessel-visits/{id}` | Replace a visit | 200 | 400, 404, 409 |
| DELETE | `/api/v1/vessel-visits/{id}` | Delete a visit | 204 | 404 |

`status` is one of `SCHEDULED`, `ARRIVED`, `DEPARTED`, `CANCELLED`.

Request body (POST and PUT):

| Field | Rules |
| --- | --- |
| `vesselName` | required, up to 80 characters |
| `imoNumber` | required, format `IMO` + 7 digits, unique across visits |
| `berthCode` | required, up to 10 characters |
| `eta` | required, ISO-8601 local date-time |
| `etd` | required, must be after `eta` |
| `status` | required, one of the four statuses |

### Examples

All examples below are real responses from a local run with the seed data in place.

**List all visits**

```bash
curl http://localhost:8080/api/v1/vessel-visits
```

```
HTTP/1.1 200
Content-Type: application/json

[{"id":4,"vesselName":"Maersk Titan","imoNumber":"IMO9811003","berthCode":"B15","eta":"2026-12-10T11:00:00","etd":"2026-12-11T08:00:00","status":"DEPARTED"},
 {"id":1,"vesselName":"MSC Aria","imoNumber":"IMO9811000","berthCode":"B12","eta":"2026-12-12T06:00:00","etd":"2026-12-13T18:00:00","status":"SCHEDULED"},
 {"id":2,"vesselName":"Ever Given","imoNumber":"IMO9811001","berthCode":"B07","eta":"2026-12-12T09:30:00","etd":"2026-12-12T22:00:00","status":"ARRIVED"},
 {"id":3,"vesselName":"CMA Ceti","imoNumber":"IMO9811002","berthCode":"B03","eta":"2026-12-14T04:15:00","etd":"2026-12-15T10:00:00","status":"SCHEDULED"}]
```

(The real response is one line; it is wrapped here for readability.)

**Filter by status**

```bash
curl "http://localhost:8080/api/v1/vessel-visits?status=ARRIVED"
```

```
HTTP/1.1 200
Content-Type: application/json

[{"id":2,"vesselName":"Ever Given","imoNumber":"IMO9811001","berthCode":"B07","eta":"2026-12-12T09:30:00","etd":"2026-12-12T22:00:00","status":"ARRIVED"}]
```

**Create a visit**

```bash
curl -i -X POST http://localhost:8080/api/v1/vessel-visits \
  -H 'Content-Type: application/json' \
  -d '{"vesselName":"Ocean Pioneer","imoNumber":"IMO9123456","berthCode":"B21","eta":"2026-12-20T08:00:00","etd":"2026-12-21T16:30:00","status":"SCHEDULED"}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/api/v1/vessel-visits/5
Content-Type: application/json

{"id":5,"vesselName":"Ocean Pioneer","imoNumber":"IMO9123456","berthCode":"B21","eta":"2026-12-20T08:00:00","etd":"2026-12-21T16:30:00","status":"SCHEDULED"}
```

**Update a visit**

```bash
curl -i -X PUT http://localhost:8080/api/v1/vessel-visits/2 \
  -H 'Content-Type: application/json' \
  -d '{"vesselName":"Ever Given","imoNumber":"IMO9811001","berthCode":"B08","eta":"2026-12-12T09:30:00","etd":"2026-12-13T02:00:00","status":"DEPARTED"}'
```

```
HTTP/1.1 200
Content-Type: application/json

{"id":2,"vesselName":"Ever Given","imoNumber":"IMO9811001","berthCode":"B08","eta":"2026-12-12T09:30:00","etd":"2026-12-13T02:00:00","status":"DEPARTED"}
```

**Delete a visit**

```bash
curl -i -X DELETE http://localhost:8080/api/v1/vessel-visits/4
```

```
HTTP/1.1 204
```

**Not found**

```bash
curl -i http://localhost:8080/api/v1/vessel-visits/9999
```

```
HTTP/1.1 404
Content-Type: application/json

{"timestamp":"2026-12-11T16:10:59.785122270+02:00","status":404,"error":"Not Found","message":"No vessel visit found with id 9999","path":"/api/v1/vessel-visits/9999"}
```

**Validation failure**

```bash
curl -i -X POST http://localhost:8080/api/v1/vessel-visits \
  -H 'Content-Type: application/json' \
  -d '{"vesselName":"  ","imoNumber":"12345","berthCode":"B21","eta":"2026-12-21T08:00:00","etd":"2026-12-20T08:00:00","status":"SCHEDULED"}'
```

```
HTTP/1.1 400
Content-Type: application/json

{"timestamp":"2026-12-11T16:10:59.757981328+02:00","status":400,"error":"Bad Request","message":"Request validation failed","path":"/api/v1/vessel-visits","fieldErrors":{"imoNumber":"imoNumber must look like IMO1234567","etdAfterEta":"etd must be after eta","vesselName":"vesselName is required"}}
```

**Duplicate IMO number**

```
HTTP/1.1 409
Content-Type: application/json

{"timestamp":"2026-12-11T16:11:21.720262182+02:00","status":409,"error":"Conflict","message":"A vessel visit already exists for IMO number IMO9811000","path":"/api/v1/vessel-visits"}
```

### Error format

Every failing request returns the same JSON shape, so a client only has to handle one contract:

```json
{
  "timestamp": "2026-12-11T16:10:59.785122270+02:00",
  "status": 404,
  "error": "Not Found",
  "message": "No vessel visit found with id 9999",
  "path": "/api/v1/vessel-visits/9999",
  "fieldErrors": { "vesselName": "vesselName is required" }
}
```

`fieldErrors` only appears on validation failures.

## What this project demonstrates

The parts I care about in a backend service are here in miniature: a layered structure where the
controller only deals with HTTP, the service holds the rules, and the entity never leaves the
database boundary; validation declared on the DTO instead of scattered through `if` statements,
including a cross-field check that `etd` comes after `eta`; a single error contract for every
failure path so clients are not surprised by a stack trace; HTTP semantics taken seriously
(201 with `Location` on create, 204 on delete, 404 for a missing id, 409 for a real conflict,
400 rather than 500 for a bad query value); and tests that go through the HTTP layer so a
regression in the mapping or the status codes fails the build.

The schema is small but not accidental: a unique constraint on the IMO number and a check
constraint on the status column back up the validation in the code.

## License

MIT
