package com.danielmarques.payrecon.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Uma transacao como o provedor de pagamento a reporta.
 *
 * O par (provedor, idExterno) identifica a transacao no mundo real. E a
 * chave que impede duplicidade quando o mesmo evento chega mais de uma vez.
 *
 * ocorridaEm e o instante no provedor e criadaEm e o instante em que
 * gravamos. Os dois existem porque a janela de conciliacao usa a data do
 * provedor, nunca a nossa: um webhook atrasado nao deve empurrar a
 * transacao para o dia errado.
 */
@Entity
@Table(name = "transacao_pagamento")
public class TransacaoPagamento {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "provedor", nullable = false, length = 40)
    private String provedor;

    @Column(name = "id_externo", nullable = false, length = 120)
    private String idExterno;

    @Column(name = "valor", nullable = false, precision = 18, scale = 2)
    private BigDecimal valor;

    @Column(name = "moeda", nullable = false, length = 3)
    private String moeda;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 30)
    private SituacaoTransacao situacao;

    @Column(name = "ocorrida_em", nullable = false)
    private OffsetDateTime ocorridaEm;

    @Column(name = "criada_em", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime criadaEm;

    protected TransacaoPagamento() {
        // Exigido pelo JPA. As instancias nascem pelo insert do repositorio.
    }

    public UUID getId() {
        return id;
    }

    public String getProvedor() {
        return provedor;
    }

    public String getIdExterno() {
        return idExterno;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getMoeda() {
        return moeda;
    }

    public SituacaoTransacao getSituacao() {
        return situacao;
    }

    public OffsetDateTime getOcorridaEm() {
        return ocorridaEm;
    }

    public OffsetDateTime getCriadaEm() {
        return criadaEm;
    }
}
