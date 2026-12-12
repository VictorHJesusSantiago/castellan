package io.castellan.ledger.api.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record TransferRequest(
        @NotNull UUID sourceAccountId,
        @NotNull UUID destinationAccountId,
        @NotNull @Valid MoneyDto amount,
        @Size(max = 1_000) String description,
        @NotBlank @Size(max = 249) String idempotencyKey
) {
}
