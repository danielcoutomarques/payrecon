package com.danielmarques.payrecon.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

/** Janela de conciliacao. O fim e exclusivo: [inicioPeriodo, fimPeriodo). */
public record RequisicaoConciliacao(
        @NotNull OffsetDateTime inicioPeriodo,
        @NotNull OffsetDateTime fimPeriodo
) {
}
