# Test note

Run everything with `mvn verify`. It also runs on GitHub after every push.

There are 62 tests: the 13 that came with the project, unchanged, and 49 new ones.

## What is tested

- **Booking a free table:** the 201 answer, the `Location` header and the saved booking.
- **Each refusal:** missing or badly written fields, a past date, a time outside opening
  hours, a party that is too big, an unknown table and a table that is taken.
- **Retries:** the same request sent twice leaves one booking and gets the same answer.
- **Retries at the same moment:** 50 copies sent together leave one booking.
- **Many diners at once:** 50 people want the same table, and exactly one gets it.
- **A retry after cancelling:** the table is not booked again.
- **History:** created, changed and cancelled bookings can all be looked up.
- **Free slots:** only tables that fit, and only times that are open.
- **The API description:** the saved copy matches the running API.

Two checks were also done by hand. With the lock removed, both "at once" tests failed. With the
key check switched off, three of the retry tests failed. So these tests do notice when the
protection is missing.

The build fails if any line or branch is untested. The only exception is the small class that
starts the application. Full coverage shows that the code ran, not that it is perfect, so the
gaps below still matter.

## What is not tested

- **Restarting the app.** Everything is kept in memory, so a restart loses bookings, history
  and keys. A retry sent after a restart would book again.
- **Two copies of the app running together.** The lock only works inside one copy. A shared
  database would be needed.
- **A real dropped connection.** The tests send the request twice, which is what the server
  sees, but they do not cut a network connection.
- **Heavy traffic.** 50 requests at once is the most I tried. All bookings share one lock,
  even for different tables, so a very busy system would need something finer.
- **Remembered keys piling up.** Keys are never deleted, and nothing measures the memory used.
- **Who is allowed to do what.** The API has no login, so there is nothing to test yet.
- **Deleting a table while someone is booking it.** Table changes do not use the booking lock.
- **The old endpoint's double bookings.** They still happen there, on purpose. No test covers it.
