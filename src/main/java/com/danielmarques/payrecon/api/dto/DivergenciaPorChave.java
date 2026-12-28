package com.danielmarques.payrecon.api.dto;

/** Ocorrencias acumuladas de uma chave (provedor, idExterno) ao longo das execucoes. */
public record DivergenciaPorChave(String provedor, String idExterno, long ocorrencias) {
}
