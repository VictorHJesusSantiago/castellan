package io.castellan.ledger.api.web.dto;

import java.util.List;

/** Bounded audit result; advance both cursors to retrieve the next slice. */
public record AuditHistoryPage(
        List<AuditEventDto> events,
        long nextAccountVersion,
        long nextLedgerVersion,
        boolean hasMore) {

    public AuditHistoryPage {
        events = List.copyOf(events);
    }
}
