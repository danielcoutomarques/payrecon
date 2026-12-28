package com.danielmarques.payrecon.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Execucao de conciliacao sem a lista de divergencias.
 *
 * A listagem usa este record em vez de RespostaConciliacao: quem olha o
 * historico quer os contadores, e carregar as divergencias de todas as
 * execucoes de uma pagina seria trabalho a toa. O detalhe por id continua
 * sendo RespostaConciliacao.
 */
public record ResumoExecucaoConciliacao(
        UUID execucaoId,
        OffsetDateTime inicioPeriodo,
        OffsetDateTime fimPeriodo,
        int totalConciliadas,
        int totalDivergentes
) {
}
