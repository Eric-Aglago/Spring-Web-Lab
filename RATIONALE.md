# Why I built it this way

`DESIGN.md` says what the feature does. This page explains the choices behind it.

## The problem in one story

Yaa books table 3. The booking is saved, but her connection drops before the answer reaches
her phone. The app tries again. In the old API that second try became a second booking.

The server cannot tell whether the second request is Yaa trying again or a new booking.
Only the app knows, so the app has to say so.

## How a retry stays safe

The app makes up a unique key for each booking attempt and sends the same key every time it
tries again. The server remembers which booking each key created.

- **New key:** check the booking, save it and remember the key.
- **Known key, same details:** send back the first answer. Save nothing.
- **Known key, different details:** refuse, because something is wrong in the app.

If two copies arrive at the same moment, a lock makes the second wait for the first. By the
time it gets its turn, the key is already there.

### What I decided against

- **Relying on the "table is taken" check.** It would stop the duplicate, but tell Yaa that
  her own table was taken. She might then book somewhere else.
- **Comparing the booking details only.** If Yaa cancels and books the same slot again on
  purpose, that looks exactly like a late retry. The key tells them apart.

## Why these status codes

- **201 for a new booking.** Something was created, and `Location` says where it is.
- **201 again for a retry.** The app never received the first answer, so it gets that same
  answer now. It does not need special code for retries.
- **409 when the table is taken.** Nothing is wrong with the request. It clashes with a
  booking that already exists, and choosing another slot can solve it.
- **409 when a key is reused for a different booking.** It clashes with what that key already
  did. The `fields` part names the key, so the app can tell the two kinds of 409 apart.
- **404 when the table does not exist.** The table is part of the address, and there is
  nothing at that address.
- **400 when the diner must correct something**, such as a party of 5 at a table for 4. The
  `fields` part says what to correct.

## Why the old endpoints still allow double bookings

The booking app uses `POST /api/reservations` today, and its behaviour must not change. So the
protection is on a new endpoint, and the app becomes safe when it switches over. Both use the
same list of bookings, so the new endpoint never books over an old one.

The old endpoints do gain one thing: their changes are now written to the history. Their
answers are the same as before.

## How the waitlist will fit

Nothing I built has to be rewritten:

1. Joining the queue becomes a new endpoint. A full slot still answers 409, and the app can
   then ask "would you like to join the waitlist?"
2. Every cancellation already goes through one method, `ReservationService.cancel`. That is
   the place to offer the table to the next person.
3. Accepting the offer can use `TableBooker`, so it follows the same rules and cannot
   double-book.

I have not added any waitlist code, because the owner has not asked for it yet.

## My improvement: showing free slots

Before, a diner could only guess a time and hope. Now the app can ask which tables are free
for a date and party size, and show only times that can be booked.

- **For diners:** fewer refusals and less guessing.
- **For the restaurant:** fewer people giving up after several taken times.

It uses the same rules as booking, so it never offers a time that the booking endpoint would
call invalid. It does not replace the 409, because someone else can take a slot after it has
been shown. It does not make retries safe either. That is the key's job.

## One request, step by step

| Step | Class | What it does |
|---|---|---|
| 1 | `TableReservationController` | Reads the request and later builds the 201 answer |
| 2 | `TableReservationService` | Checks the key is present, then takes the lock |
| 3 | `RetryGuard` | Asks "have I seen this key before?" If so, returns the first booking |
| 4 | `TableBooker` | Finds the table, or answers 404 |
| 5 | `BookingRules` | Checks date, time and party size, or answers 400 |
| 6 | `TableSchedule` | Checks for an overlapping booking; if there is one, 409 |
| 7 | `ReservationRepository` | Saves the booking |
| 8 | `HistoryRecorder` | Writes down that it was created |
| 9 | `RetryGuard` | Remembers the key |

On a retry, the request stops at step 3. After a retry there is still one booking, one history
entry and one remembered key.

`GlobalExceptionHandler` turns every refusal into the same error shape.
