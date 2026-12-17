package com.selassies.table.service;

import com.selassies.table.exception.IdempotencyKeyReusedException;
import com.selassies.table.model.IdempotencyRecord;
import com.selassies.table.model.Reservation;
import com.selassies.table.repository.IdempotencyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Makes sure one key creates at most one booking. Callers must hold the {@link BookingLock}.
 * A refused booking does not use up its key, so the same request can succeed later.
 */
@Component
public class RetryGuard {

    private static final Logger LOG = LoggerFactory.getLogger(RetryGuard.class);

    private final IdempotencyRepository usedKeys;
    private final TableBooker booker;

    public RetryGuard(IdempotencyRepository usedKeys, TableBooker booker) {
        this.usedKeys = usedKeys;
        this.booker = booker;
    }

    public Reservation bookOnce(IdempotencyKey key, Reservation requested) {
        Optional<IdempotencyRecord> earlier = usedKeys.findByKey(key.value());
        if (earlier.isPresent()) {
            return replay(earlier.get().booked(), requested);
        }
        Reservation booked = booker.book(requested);
        usedKeys.save(new IdempotencyRecord(key.value(), booked));
        return booked;
    }

    private Reservation replay(Reservation booked, Reservation requested) {
        if (!booked.hasSameDetailsAs(requested)) {
            throw new IdempotencyKeyReusedException();
        }
        LOG.info("Replayed the answer for reservation {}", booked.getId());
        return booked;
    }
}
