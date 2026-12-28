package com.danielmarques.payrecon.api.dto;

import java.util.List;

/**
 * Resposta de GET /api/v1/divergencias/resumo.
 *
 * totalExecucoes conta quantas rodadas diferentes contribuiram para o total;
 * totalOcorrencias e a soma das linhas de divergencia_conciliacao. Os dois
 * numeros nao coincidem por construcao: uma execucao grava varias linhas.
 */
public record ResumoDivergencias(
        long totalOcorrencias,
        long totalExecucoes,
        List<ContagemPorTipo> porTipo,
        List<DivergenciaPorChave> maisFrequentes
) {
}
