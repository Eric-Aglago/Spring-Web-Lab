# Selassie's Table: Reservations API

Starter repository for the **Spring Web Fundamentals** applied lab. Read the lab
brief alongside this repository; it explains the business, what you must deliver,
and how your work is assessed.

## What this is

The working, layered Spring Boot API (Spring Boot 4.1, JDK 21) that Selassie's Table's
booking app uses today: controller, service and repository layers, request and response
DTOs with validation, and a global error handler. It stores data in memory.

## Running it

Needs JDK 21 and Maven.

```bash
mvn spring-boot:run      # starts the API on http://localhost:8080
mvn test                 # runs the tests
mvn verify               # runs the tests and checks coverage (report: target/site/jacoco/index.html)
```

The API description is at `http://localhost:8080/swagger-ui.html`, with a copy in
[docs/openapi.json](docs/openapi.json). A test fails if the copy is out of date. To refresh it,
start the API and run:

```bash
curl -o docs/openapi.json http://localhost:8080/v3/api-docs
```

## Booking settings

The owner can change these in `src/main/resources/application.properties`:

| Setting | Now | Meaning |
| --- | --- | --- |
| `booking.first-start` | 12:00 | Earliest start time |
| `booking.last-start` | 20:00 | Latest start time |
| `booking.start-interval` | 30m | Gap between start times |
| `booking.length` | 2h | How long a booking holds the table |
| `restaurant.time-zone` | Africa/Accra | Used to decide whether a time has passed |

## The endpoints

| Method | Path | What it does |
| --- | --- | --- |
| GET | `/api/tables` | List the tables |
| GET | `/api/tables/{id}` | Fetch one table |
| POST | `/api/tables` | Add a table |
| PUT | `/api/tables/{id}` | Change a table |
| DELETE | `/api/tables/{id}` | Remove a table |
| POST | `/api/tables/{tableId}/reservations` | Reserve a table; needs an `Idempotency-Key` header, so a retry never books twice |
| GET | `/api/availability?date=YYYY-MM-DD&partySize=N` | Find free slots for a party |
| GET | `/api/reservations` | List reservations (optional `?date=YYYY-MM-DD`) |
| GET | `/api/reservations/{id}` | Fetch one reservation |
| POST | `/api/reservations` | Make a reservation |
| PUT | `/api/reservations/{id}` | Change a reservation |
| DELETE | `/api/reservations/{id}` | Cancel a reservation |
| GET | `/api/reservations/{id}/history` | See what happened to a reservation, even a cancelled one |

The booking app depends on these endpoints, and the existing tests describe how they
behave today. Both must still hold when you are done.

## Try a safe retry

Run this twice. Both answers are the same, and only one reservation is created. Use a date
that has not passed.

```bash
curl -i -X POST http://localhost:8080/api/tables/3/reservations \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: my-first-booking" \
  -d '{"date":"2027-12-24","time":"19:30","partySize":3,"guestName":"Yaa Boateng","phone":"0209988776"}'
```

## Read more

- [DESIGN.md](DESIGN.md): the problems found, the endpoints and what happens on a retry
- [RATIONALE.md](RATIONALE.md): why it was built this way
- [TESTING.md](TESTING.md): what is tested and what is not
