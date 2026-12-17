package com.selassies.table.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Lets one booking change run at a time. The thread-safe maps protect single steps only;
 * checking and then saving is two steps, and nothing may happen in between.
 */
@Component
public class BookingLock {

    private final Lock lock = new ReentrantLock();

    public <T> T runExclusively(Supplier<T> change) {
        lock.lock();
        try {
            return change.get();
        } finally {
            lock.unlock();
        }
    }
}
