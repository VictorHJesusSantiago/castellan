package io.castellan.flow.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeployProcessRequest(@NotBlank @Size(max = 249) String processId,
                                   @NotBlank @Size(max = 1_000_000) String bpmnXml) {
}
