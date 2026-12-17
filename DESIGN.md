# Design: Reserve a Table

A diner picks a table, date, time and party size. The API books it, says clearly
when the table is taken, and never books twice when the same request arrives twice.
Existing endpoints keep behaving exactly as they do today.

## 1. Problems found in the starter, ranked

Each was reproduced against the running, unmodified starter. Ranked by harm to
the business, then by how likely it is to happen.

| Rank | Severity | Problem | Evidence | What we do |
|---|---|---|---|---|
| 1 | Critical | A retry creates a second booking | Same `POST /api/reservations` twice gave `201` with ids 3 and 4 | Idempotency key on the new endpoint |
| 2 | Critical | A taken table can be booked again | The same two bookings hold table 3 at the same time; `PUT` can also move a booking onto a taken slot | Overlap check and lock on the new endpoint |
| 3 | High | Booking history is lost | After `DELETE`, the booking returns `404` and no record remains; `PUT` overwrites the old details | Append-only history |
| 4 | High | A party can be bigger than the table | Party of 50 accepted on a 2-seat table | `400` on the new endpoint |
| 5 | Medium | Diners cannot see what is free | No endpoint for it, so they must guess | Free slot search (our improvement) |
| 6 | Medium | OpenAPI is wrong | Lists only `200`, but creates return `201`, deletes return `204`, and no errors are shown | Correct the description |
| 7 | Medium | A table with bookings can be deleted | Deleted table 3; its bookings still point to it | Recorded, not fixed: changes an existing endpoint |
| 8 | Low | Past dates are accepted | Booking for 2020-01-01 returned `201` | `400` on the new endpoint |
| 9 | Low | Two error shapes exist | Malformed JSON returns Spring's default body, without `message` or `fields` | New endpoints always use the `ApiError` shape |

**Limit we accept:** problems 1, 2, 4 and 8 remain on the old `POST` and `PUT`
`/api/reservations`, because fixing them there would change endpoints the booking app
depends on. The app gets the protection by moving to the new endpoint.

## 2. Resource model

- **Table**: existing.
- **Reservation**: existing. Old and new endpoints share one store, so each sees the
  other's bookings.
- **Idempotency record** (internal): key, request details, original response.
- **History event**: what happened (`CREATED`, `CHANGED`, `CANCELLED`), when, and the
  booking before and after. Never edited or deleted.

## 3. Endpoints

| Verb and URI | Purpose | Success | Errors |
|---|---|---|---|
| `POST /api/tables/{tableId}/reservations` | Reserve a table | `201` + `Location: /api/reservations/{id}` | `400`, `404`, `409` |
| `GET /api/reservations/{id}/history` | Reconstruct a booking, even a cancelled one | `200` | `404` |
| `GET /api/availability?date=&partySize=` | Free slots (improvement) | `200`, empty list if none | `400` |

Reserve request, with the required header `Idempotency-Key: <unique value>`:

```json
{ "date": "2026-12-24", "time": "19:30", "partySize": 3,
  "guestName": "Yaa Boateng", "phone": "0209988776" }
```

The response has the same fields as the existing reservation response.

### Why each status code

| Code | When | Why |
|---|---|---|
| `201` | Booked | A new resource exists, and `Location` says where |
| `400` | Missing or invalid field or key, past date or time, time outside opening hours, party too big | The caller must correct the request; `fields` names the problem |
| `404` | Unknown table | The resource in the URI does not exist |
| `409` | Table taken | The request is valid but conflicts with the current bookings |
| `409` | Key already used with different details | It conflicts with the recorded request; `fields` names `Idempotency-Key` so the app can tell the two apart |

Errors use the existing `ApiError` shape: `timestamp`, `status`, `error`, `message`, `fields`.

## 4. When the same request arrives twice

The app creates one key per booking attempt and reuses it for every retry.

| | What happens | Response | Bookings stored |
|---|---|---|---|
| First time | Key is new. Checks pass. Booking, key and history are saved together | `201`, id 3 | 1 |
| Second time | Key is known and details match. Nothing is saved | Same `201`, body and `Location` | Still 1 |
| Both at once | The lock lets one through; the other waits, then finds the key | Same `201` for both | Still 1 |
| Same key, different details | Refused, nothing is saved | `409` | Still 1 |
| Retry after cancellation | The original response is replayed; the table is not rebooked | Same `201` | 0 active |

Refused requests do not use up the key, so the same request can succeed later if the
slot frees up.

### Why an idempotency key

- **Comparing details only** (same guest, table and time) has to guess intent: it cannot
  tell a late retry from a genuine rebooking after a cancellation.
- **The overlap check alone** prevents the duplicate, but tells a diner whose booking
  succeeded that the table is taken.
- **`PUT` with an id chosen by the client** is naturally repeatable, but our ids are
  assigned by the server.

We return the original `201` rather than `200` so that a retrying app needs no special case.

## 5. Where the rules live

| Layer | Knows | Does not know |
|---|---|---|
| Controller | HTTP: header, body, status, `Location` | Booking rules |
| Service | All booking rules, and the lock | HTTP |
| Repository | How to store and find data | Why something is allowed |

Inside one lock, the service:

1. looks up the key, and replays or refuses if it is known
2. checks the table exists (`404`)
3. checks date, opening hours and party size (`400`)
4. checks for an overlapping booking (`409`)
5. saves the booking, key and history

The key comes first so that a late retry still gets its original answer, even if the
booking time has passed or the table has been removed. For the same reason, the
past-date check is here and not an annotation on the request DTO.

The old create, update and cancel use the same lock and record history. Their
responses do not change.

## 6. Assumptions to confirm with the owner

- A booking lasts 2 hours: 19:00 blocks 19:30, but not 21:00.
- Bookings start every 30 minutes from 12:00 to 20:00. These are settings, not fixed in code.
- Both the reserve and availability endpoints use these same rules.

## 7. The coming change: a waitlist

- Joining is a new resource, for example `POST /api/tables/{tableId}/waitlist`. The
  reserve endpoint still returns `409` when a slot is full; the app can then offer the queue.
- All cancellations pass through one service method, which is where a freed slot would be
  offered to the next diner.
- Accepting an offer uses the same checks and lock, so it cannot double-book.
- If offers hold a slot for a while, the overlap check also looks at held slots.

Only new endpoints are added, so existing callers are unaffected.

## 8. Improvement: free slot search

Returns each table big enough for the party, with its free start times. Diners choose
from slots that are open, so fewer bookings are refused with `409`.

It does not replace the `409`: someone else can take a slot after the diner sees it. It
does not make retries safe either; the idempotency key does that.

## 9. Guest data

- The history response leaves out the guest's name and phone number. Table, date, time
  and party size are enough to settle most disputes, and the full details stay in the store.
- Logs contain booking and table ids only, never names, phone numbers or keys.

## 10. Known limits

- **The API has no login.** Anyone who can reach it can read the bookings, including phone
  numbers from the existing endpoints. Adding a login there would break the booking app, so
  it needs its own piece of work. Until then the API should not be open to the internet.
- Data is in memory, so bookings, keys and history are lost on restart.
- The lock works for one running copy of the app. Several copies would need a shared
  database with unique constraints and transactions.
- Keys are never removed. A production version would expire them.
