package io.castellan.ledger.application;

import io.castellan.ledger.domain.AccountId;
import io.castellan.ledger.domain.TenantId;

import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/** Fixed-size, process-local striped locks shared by account lifecycle and posting commands. */
public final class AccountOperationLock {

    private static final int STRIPE_COUNT = 256;
    private final ReentrantLock[] stripes = new ReentrantLock[STRIPE_COUNT];

    public AccountOperationLock() {
        for (int i = 0; i < stripes.length; i++) {
            stripes[i] = new ReentrantLock();
        }
    }

    public <T> T withLocks(TenantId tenantId, Collection<AccountId> accountIds, Supplier<T> operation) {
        int[] indexes = accountIds.stream()
                .mapToInt(id -> Math.floorMod(Objects.hash(tenantId, id), STRIPE_COUNT))
                .distinct()
                .sorted()
                .toArray();
        for (int index : indexes) {
            stripes[index].lock();
        }
        try {
            return operation.get();
        } finally {
            for (int i = indexes.length - 1; i >= 0; i--) {
                stripes[indexes[i]].unlock();
            }
        }
    }
}
