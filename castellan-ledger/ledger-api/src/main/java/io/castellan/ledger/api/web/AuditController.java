package io.castellan.ledger.api.web;

import io.castellan.ledger.api.tenant.TenantContext;
import io.castellan.ledger.api.web.dto.AuditEventDto;
import io.castellan.ledger.api.web.dto.AuditHistoryPage;
import io.castellan.ledger.domain.AccountId;
import io.castellan.ledger.domain.Streams;
import io.castellan.ledger.domain.TenantId;
import io.castellan.ledger.domain.events.DomainEvent;
import io.castellan.ledger.domain.events.TransactionPosted;
import io.castellan.ledger.domain.ports.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The account's audit trail: its own lifecycle events (opened/frozen/unfrozen/closed, from
 * {@code Streams.account}) merged with every {@link TransactionPosted} in the tenant's ledger
 * stream that actually touches this account (a posting naming it in either direction), sorted
 * chronologically. The paged route bounds both stream reads; the legacy array route is capped at
 * 200 source events and directs larger histories to pagination.
 *
 * <p>Scope cut: {@code FraudFlagRaised} events aren't cross-referenced in here even when they
 * relate to a transaction touching this account (they carry a transaction id, not an account id,
 * so joining them in would mean an extra pass correlating transaction ids) -- a real deployment
 * wanting that would extend this query, not rearchitect it.
 */
@RestController
@RequestMapping("/audit/accounts")
public class AuditController {

    private static final int LEGACY_RESPONSE_LIMIT = 200;

    private final EventStore eventStore;

    public AuditController(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    @GetMapping("/{id}")
    public List<AuditEventDto> legacyHistory(@PathVariable("id") String id) {
        TenantId tenantId = TenantContext.current();
        AccountId accountId = AccountId.of(id);
        String accountStream = Streams.account(tenantId, accountId);
        String ledgerStream = Streams.ledger(tenantId);
        long accountVersion = eventStore.currentVersion(accountStream);
        long ledgerVersion = eventStore.currentVersion(ledgerStream);
        if (accountVersion > LEGACY_RESPONSE_LIMIT
                || ledgerVersion > LEGACY_RESPONSE_LIMIT - accountVersion) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                    "audit history exceeds the legacy response limit; use /audit/accounts/{id}/pages");
        }
        List<DomainEvent> accountEvents = eventStore.loadPage(accountStream, 1, (int) Math.max(1, accountVersion));
        List<DomainEvent> ledgerEvents = eventStore.loadPage(ledgerStream, 1, (int) Math.max(1, ledgerVersion));
        if (eventStore.currentVersion(accountStream) > accountVersion
                || eventStore.currentVersion(ledgerStream) > ledgerVersion) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "audit history changed while reading; retry or use the paged endpoint");
        }
        return mergeEvents(accountId, accountEvents, ledgerEvents);
    }

    @GetMapping("/{id}/pages")
    public AuditHistoryPage history(
            @PathVariable("id") String id,
            @RequestParam(defaultValue = "1") long accountFromVersion,
            @RequestParam(defaultValue = "1") long ledgerFromVersion,
            @RequestParam(defaultValue = "100") int limit) {
        TenantId tenantId = TenantContext.current();
        AccountId accountId = AccountId.of(id);
        long accountCursor = Math.max(1, accountFromVersion);
        long ledgerCursor = Math.max(1, ledgerFromVersion);
        int pageSize = Math.max(1, Math.min(limit, 200));

        List<DomainEvent> accountEvents = eventStore.loadPage(
                Streams.account(tenantId, accountId), accountCursor, pageSize);
        List<DomainEvent> ledgerEvents = eventStore.loadPage(Streams.ledger(tenantId), ledgerCursor, pageSize);
        return new AuditHistoryPage(mergeEvents(accountId, accountEvents, ledgerEvents),
                accountCursor + accountEvents.size(), ledgerCursor + ledgerEvents.size(),
                accountEvents.size() == pageSize || ledgerEvents.size() == pageSize);
    }

    private static List<AuditEventDto> mergeEvents(
            AccountId accountId, List<DomainEvent> accountEvents, List<DomainEvent> ledgerEvents) {
        List<DomainEvent> events = new ArrayList<>(accountEvents);
        for (DomainEvent event : ledgerEvents) {
            if (event instanceof TransactionPosted posted
                    && posted.postings().stream().anyMatch(p -> p.accountId().equals(accountId))) {
                events.add(event);
            }
        }
        events.sort(Comparator.comparing(DomainEvent::occurredAt));
        return events.stream().map(AuditEventDto::of).toList();
    }
}
