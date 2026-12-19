package com.danielmarques.payrecon.api.dto;

import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RequisicaoIngestao(
        @NotBlank @Size(max = 40) String provedor,
        @NotBlank @Size(max = 120) String idExterno,
        @NotNull @Digits(integer = 16, fraction = 2) BigDecimal valor,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String moeda,
        @NotNull SituacaoTransacao situacao,
        @NotNull OffsetDateTime ocorridaEm
) {
}
