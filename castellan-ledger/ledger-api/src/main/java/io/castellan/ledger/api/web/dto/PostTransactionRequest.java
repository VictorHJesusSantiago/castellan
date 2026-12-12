package io.castellan.ledger.api.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record PostTransactionRequest(
        @NotEmpty @Size(min = 2, max = 1_000) @Valid List<PostingDto> postings,
        @Size(max = 1_000) String description,
        @Size(max = 50) Map<String, String> metadata,
        @NotBlank @Size(max = 249) String idempotencyKey
) {
}
