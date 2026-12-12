package io.castellan.ledger.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OpenAccountRequest(
        @NotBlank @Size(max = 200) String ownerName,
        @NotBlank @Size(min = 3, max = 3) String currency
) {
}
