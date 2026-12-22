package com.danielmarques.payrecon.api.dto;

import com.danielmarques.payrecon.dominio.TipoDivergencia;

import java.math.BigDecimal;

/** Uma divergencia encontrada, com os dois lados quando existem. */
public record DivergenciaResumo(
        TipoDivergencia tipo,
        String provedor,
        String idExterno,
        BigDecimal valorProvedor,
        BigDecimal valorInterno,
        String situacaoProvedor,
        String situacaoInterno
) {
}
