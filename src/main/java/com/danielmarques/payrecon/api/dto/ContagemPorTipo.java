package com.danielmarques.payrecon.api.dto;

import com.danielmarques.payrecon.dominio.TipoDivergencia;

/**
 * Quantas linhas de divergencia existem de um tipo, somando todas as
 * execucoes consideradas pelo filtro.
 *
 * O numero e de OCORRENCIAS, nao de transacoes distintas: a mesma transacao
 * pode divergir em varias rodadas e um par pode gerar duas linhas.
 */
public record ContagemPorTipo(TipoDivergencia tipo, long ocorrencias) {
}
