package com.danielmarques.payrecon.api.dto;

import com.danielmarques.payrecon.dominio.SituacaoTransacao;
import com.danielmarques.payrecon.dominio.TransacaoPagamento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RespostaTransacao(
        UUID id,
        String provedor,
        String idExterno,
        BigDecimal valor,
        String moeda,
        SituacaoTransacao situacao,
        OffsetDateTime ocorridaEm,
        OffsetDateTime criadaEm
) {
    public static RespostaTransacao de(TransacaoPagamento transacao) {
        return new RespostaTransacao(
                transacao.getId(),
                transacao.getProvedor(),
                transacao.getIdExterno(),
                transacao.getValor(),
                transacao.getMoeda(),
                transacao.getSituacao(),
                transacao.getOcorridaEm(),
                transacao.getCriadaEm()
        );
    }
}
