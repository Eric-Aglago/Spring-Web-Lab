package com.selassies.table.repository;

import com.selassies.table.model.IdempotencyRecord;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class IdempotencyRepository {

    private final Map<String, IdempotencyRecord> store = new ConcurrentHashMap<>();

    public Optional<IdempotencyRecord> findByKey(String key) {
        return Optional.ofNullable(store.get(key));
    }

    public void save(IdempotencyRecord idempotencyRecord) {
        store.put(idempotencyRecord.key(), idempotencyRecord);
    }
}
