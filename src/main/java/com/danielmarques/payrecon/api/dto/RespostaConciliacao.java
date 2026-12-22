package com.danielmarques.payrecon.api.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Resultado de uma execucao de conciliacao. */
public record RespostaConciliacao(
        UUID execucaoId,
        OffsetDateTime inicioPeriodo,
        OffsetDateTime fimPeriodo,
        int totalConciliadas,
        int totalDivergentes,
        List<DivergenciaResumo> divergencias
) {
}
